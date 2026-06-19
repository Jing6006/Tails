package org.lj.tails.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.lj.tails.pojo.VideoCategory;

import java.util.List;

@Mapper
public interface VideoCategoryMapper {
    @Select("select id, category_name as categoryName, sort, status, create_time as createTime, update_time as updateTime from sys_video_category order by sort asc, id asc")
    List<VideoCategory> listAll();

    @Select("select id, category_name as categoryName, sort, status, create_time as createTime, update_time as updateTime from sys_video_category where status = 1 order by sort asc, id asc")
    List<VideoCategory> listEnabled();

    @Select("select count(1) from sys_video_category where id = #{id}")
    int countById(@Param("id") Long id);

    @Select("select count(1) from sys_video_category where id = #{id} and status = 1")
    int countEnabledById(@Param("id") Long id);
}
