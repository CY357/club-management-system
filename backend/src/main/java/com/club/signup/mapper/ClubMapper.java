package com.club.signup.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.club.signup.dto.ClubQueryDTO;
import com.club.signup.entity.Club;
import com.club.signup.vo.ClubVO;
import org.apache.ibatis.annotations.Param;

/**
 * 社团表持久层
 */
public interface ClubMapper extends BaseMapper<Club> {

    /**
     * 社团分页查询（关联 sys_user 带出申请人账号，供管理员审核时展示）
     *
     * @param page  分页对象
     * @param query 查询条件
     * @return 分页结果
     */
    IPage<ClubVO> selectClubPage(IPage<ClubVO> page, @Param("query") ClubQueryDTO query);

    /**
     * 社团详情
     *
     * @param id 社团ID
     * @return 社团视图，不存在返回 null
     */
    ClubVO selectClubDetail(@Param("id") Long id);
}
