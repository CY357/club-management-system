package com.club.signup.util;

import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Excel 导出工具类（Apache POI）
 * <p>
 * 设计要点：
 * <ol>
 *   <li>使用 {@link SXSSFWorkbook} 流式写盘：只在内存中保留 {@link #ROW_ACCESS_WINDOW} 行，
 *       其余行写入临时文件，导出上万条报名记录也不会撑爆堆内存；</li>
 *   <li>所有单元格统一按字符串写入，避免学号（纯数字）、手机号被 Excel 转成
 *       科学计数法或丢掉前导 0；</li>
 *   <li>文件名使用 RFC 5987 编码（filename + filename*），中文文件名在各浏览器下均正常；</li>
 *   <li>写完即刷出缓冲区，响应头中的 Content-Disposition 已由 SecurityConfig 暴露给前端。</li>
 * </ol>
 */
public final class ExcelExportUtil {

    /** xlsx 的 MIME 类型 */
    private static final String EXCEL_CONTENT_TYPE =
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";

    /** 内存中保留的行数，超出的行写入临时文件 */
    private static final int ROW_ACCESS_WINDOW = 500;

    /** 列宽上限（字符数），防止某一列内容过长导致表格变形 */
    private static final int MAX_COLUMN_WIDTH = 40;

    private ExcelExportUtil() {
    }

    /**
     * 导出 Excel 并直接写入 HTTP 响应
     *
     * @param response  响应对象
     * @param fileName  文件名（不含扩展名，可为中文）
     * @param sheetName 工作表名称
     * @param headers   表头，按列顺序
     * @param rows      数据行，每个元素按列顺序存放单元格文本（null 输出为空字符串）
     */
    public static void export(HttpServletResponse response,
                              String fileName,
                              String sheetName,
                              String[] headers,
                              List<Object[]> rows) throws IOException {
        try (SXSSFWorkbook workbook = new SXSSFWorkbook(ROW_ACCESS_WINDOW)) {
            Sheet sheet = workbook.createSheet(sheetName);
            // 冻结首行，滚动查看时表头始终可见
            sheet.createFreezePane(0, 1);

            CellStyle headerStyle = buildHeaderStyle(workbook);
            CellStyle bodyStyle = buildBodyStyle(workbook);
            int[] widths = new int[headers.length];

            Row headerRow = sheet.createRow(0);
            headerRow.setHeightInPoints(22F);
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
                widths[i] = displayWidth(headers[i]);
            }

            int rowIndex = 1;
            for (Object[] data : rows) {
                Row row = sheet.createRow(rowIndex++);
                row.setHeightInPoints(18F);
                for (int i = 0; i < headers.length; i++) {
                    String text = cellText(data, i);
                    Cell cell = row.createCell(i);
                    cell.setCellValue(text);
                    cell.setCellStyle(bodyStyle);
                    widths[i] = Math.max(widths[i], displayWidth(text));
                }
            }

            for (int i = 0; i < headers.length; i++) {
                int width = Math.min(widths[i] + 2, MAX_COLUMN_WIDTH);
                sheet.setColumnWidth(i, width * 256);
            }

            writeResponse(response, fileName, workbook);
        }
    }

    /**
     * 表头样式：加粗、浅灰底、细边框、居中
     */
    private static CellStyle buildHeaderStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        font.setFontHeightInPoints((short) 11);
        style.setFont(font);
        style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        applyThinBorder(style);
        return style;
    }

    /**
     * 数据样式：细边框、垂直居中
     */
    private static CellStyle buildBodyStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        applyThinBorder(style);
        return style;
    }

    private static void applyThinBorder(CellStyle style) {
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
    }

    /**
     * 把响应头与工作簿内容写入输出流
     */
    private static void writeResponse(HttpServletResponse response, String fileName, Workbook workbook)
            throws IOException {
        String encodedName = URLEncoder.encode(fileName + ".xlsx", StandardCharsets.UTF_8.name())
                .replaceAll("\\+", "%20");

        response.reset();
        response.setContentType(EXCEL_CONTENT_TYPE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        // filename 兼容旧浏览器，filename* 按 RFC 5987 传递中文名
        response.setHeader("Content-Disposition",
                "attachment; filename=\"" + encodedName + "\"; filename*=UTF-8''" + encodedName);

        // 容器负责关闭响应流，这里只负责写出并刷新
        OutputStream out = response.getOutputStream();
        workbook.write(out);
        out.flush();
        response.flushBuffer();
    }

    private static String cellText(Object[] data, int index) {
        if (data == null || index >= data.length || data[index] == null) {
            return "";
        }
        return String.valueOf(data[index]);
    }

    /**
     * 估算显示宽度：中文字符按 2 个字符宽计算，让列宽更接近实际显示效果
     */
    private static int displayWidth(String text) {
        if (text == null || text.isEmpty()) {
            return 6;
        }
        int width = 0;
        for (int i = 0; i < text.length(); i++) {
            width += text.charAt(i) < 256 ? 1 : 2;
        }
        return width;
    }
}
