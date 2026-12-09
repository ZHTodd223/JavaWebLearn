package org.example.mapper;

import org.apache.ibatis.annotations.*;
import org.example.pojo.Course;
import org.example.pojo.CourseCapacityVO;
import org.example.pojo.CourseEnrollmentCountVO;
import java.util.List;

@Mapper
public interface CourseMapper {
    /**
     * 新增课程，并回填课程 ID
     * @param course 课程信息
     * @return 影响的行数
     */
    @Options(useGeneratedKeys = true, keyProperty = "id")
    @Insert("insert into course(name, description, teacher_id, capacity) values (#{name}, #{description}, #{teacherId}, #{capacity})")
    int add(Course course);

    /**
     * 根据 ID 查询课程
     * @param id 课程 ID
     * @return 课程信息，不存在时返回 null
     */
    @Select("select * from course where id = #{id}")
    Course getById(Long id);

    /**
     * 根据条件查询课程列表，供分页使用
     * @param name 课程名称，支持模糊查询
     * @param status 课程状态
     * @param teacherId 讲师 ID
     * @return 课程列表
     */
    List<Course> list(@Param("name") String name, @Param("status") Integer status, @Param("teacherId") Integer teacherId);

    /**
     * 修改课程基本信息，容量不能小于已报名人数
     * @param course 包含课程 ID 和修改信息的课程对象
     * @return 影响的行数
     */
    @Update("update course set name = #{name}, description = #{description}, teacher_id = #{teacherId}, capacity = #{capacity} where id = #{id} and enrolled_count <= #{capacity}")
    int update(Course course);

    /**
     * 查询课程的报名记录数量
     * @param id 课程 ID
     * @return 报名记录数量
     */
    @Select("select count(*) from course_enrollment where course_id = #{id}")
    int countEnrollments(Long id);

    /**
     * 根据 ID 删除课程
     * @param id 课程 ID
     * @return 影响的行数
     */
    @Delete("delete from course where id = #{id}")
    int delete(Long id);

    /**
     * 修改课程报名状态
     * @param id 课程 ID
     * @param status 课程状态：0 草稿、1 开放报名、2 停止报名
     * @return 影响的行数
     */
    @Update("update course set status = #{status} where id = #{id}")
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    /**
     * 增加课程报名容量
     */
    @Update("UPDATE course " +
            "SET enrolled_count = enrolled_count + 1 " +
            "WHERE id = #{courseId} " +
            "AND status = 1 " +
            "AND enrolled_count < capacity")
    int increaseEnrolledCount(@Param("courseId") Long courseId);

    /**
     * 减少课程报名容量
     */
    @Update("UPDATE course " +
            "SET enrolled_count = enrolled_count - 1 " +
            "WHERE id = #{courseId} " +
            "AND enrolled_count >0")
    int decreaseEnrolledCount(@Param("courseId") Long courseId);

    /**
     * 课程报名人数统计，使用 course 表的 enrolled_count，所有课程都参与统计
     */
    @Select("SELECT id AS course_id, name AS course_name, IFNULL(enrolled_count, 0) AS enrolled_count " +
            "FROM course ORDER BY id ASC")
    List<CourseEnrollmentCountVO> listEnrollmentCountData();

    /**
     * 课程容量统计，剩余名额和利用率在 Service 中计算
     */
    @Select("SELECT id AS course_id, name AS course_name, capacity, " +
            "IFNULL(enrolled_count, 0) AS enrolled_count FROM course ORDER BY id ASC")
    List<CourseCapacityVO> listCapacityData();

    /**
     * 热门课程排行榜，LIMIT 使用参数绑定；人数相同时按课程ID升序保证结果稳定
     */
    @Select("SELECT id AS course_id, name AS course_name, IFNULL(enrolled_count, 0) AS enrolled_count " +
            "FROM course ORDER BY IFNULL(enrolled_count, 0) DESC, id ASC LIMIT #{limit}")
    List<CourseEnrollmentCountVO> listPopularCourses(@Param("limit") Integer limit);
}
