package org.lj.tails.mapper;

import org.apache.ibatis.annotations.*;
import org.lj.tails.pojo.Notice;
import java.util.List;

/**
 * 公告mapper接口
 */
@Mapper
public interface NoticeMapper {
    @Insert("INSERT INTO notice (title, content, create_user_id, create_user_name, create_time, status) " +
            "VALUES (#{title}, #{content}, #{createUserId}, #{createUserName}, NOW(), #{status})")
    void insert(Notice notice);

    @Select("SELECT * FROM notice WHERE status = 1 ORDER BY create_time DESC LIMIT 5")
    List<Notice> selectTop5();

    @Select("SELECT * FROM notice ORDER BY create_time DESC LIMIT #{offset}, #{pageSize}")
    List<Notice> selectPage(@Param("offset") int offset, @Param("pageSize") int pageSize);

    @Select("SELECT COUNT(*) FROM notice")
    Long count();


    @Delete("DELETE FROM notice WHERE id = #{id}")
    void deleteNotices(int id);
}