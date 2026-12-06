package com.club.signup.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * ECharts 通用出参容器
 * <p>
 * 一份数据同时提供三种形态，前端可直接拼装 option，不需要再做二次转换：
 * <ul>
 *   <li>rows：明细行，用于渲染表格 / 下载明细</li>
 *   <li>categories + series：柱状图 / 折线图，categories 直接作为 xAxis.data，
 *       series 逐项映射为 <code>{name, type:'bar', data}</code></li>
 *   <li>pie：饼图，直接作为 <code>series:[{type:'pie', data}]</code> 的 data</li>
 * </ul>
 * 示例：
 * <pre>
 * bar: option = { xAxis: { data: r.categories }, series: r.series.map(s => ({ name: s.name, type: 'bar', data: s.data })) }
 * pie: option = { series: [{ type: 'pie', data: r.pie }] }
 * </pre>
 *
 * @param <T> 明细行类型
 */
@Data
public class EChartsVO<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 明细行（表格用） */
    private List<T> rows = new ArrayList<>();

    /** 柱状图 x 轴类目 */
    private List<String> categories = new ArrayList<>();

    /** 柱状图 / 折线图的系列，一个或多个 */
    private List<Series> series = new ArrayList<>();

    /** 饼图数据（占比分析用） */
    private List<PieItem> pie = new ArrayList<>();

    public static <T> EChartsVO<T> of(List<T> rows) {
        EChartsVO<T> vo = new EChartsVO<>();
        vo.setRows(rows == null ? new ArrayList<>() : rows);
        return vo;
    }

    /**
     * 追加一个柱状图 / 折线系列
     *
     * @param name 图例名
     * @param data 与 categories 一一对应的数值
     * @param unit 单位（个 / 人次 / %），百分比系列建议前端放到第二个 y 轴
     */
    public EChartsVO<T> addSeries(String name, List<BigDecimal> data, String unit) {
        this.series.add(new Series(name, data, unit));
        return this;
    }

    public EChartsVO<T> addSeries(String name, List<BigDecimal> data) {
        return addSeries(name, data, null);
    }

    /**
     * 追加一条饼图数据
     */
    public EChartsVO<T> addPie(String name, BigDecimal value) {
        this.pie.add(new PieItem(name, value));
        return this;
    }

    /**
     * ECharts 系列：name 为图例名，data 与 categories 一一对应
     */
    @Data
    public static class Series implements Serializable {

        private static final long serialVersionUID = 1L;

        private String name;

        /** 单位：个 / 人次 / %，前端可据此决定放在哪个 y 轴 */
        private String unit;

        private List<BigDecimal> data = new ArrayList<>();

        public Series() {
        }

        public Series(String name, List<BigDecimal> data, String unit) {
            this.name = name;
            this.data = data == null ? new ArrayList<>() : data;
            this.unit = unit;
        }
    }

    /**
     * 饼图数据项：ECharts pie 的 data 元素就是 {name, value} 结构
     */
    @Data
    public static class PieItem implements Serializable {

        private static final long serialVersionUID = 1L;

        private String name;

        private BigDecimal value;

        public PieItem() {
        }

        public PieItem(String name, BigDecimal value) {
            this.name = name;
            this.value = value;
        }
    }
}
