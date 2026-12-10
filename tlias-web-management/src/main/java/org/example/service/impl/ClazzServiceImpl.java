package org.example.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.example.exception.ClazzException;
import org.example.exception.DeletionNotAllowedException;
import org.example.mapper.ClazzMapper;
import org.example.pojo.Clazz;
import org.example.pojo.ClazzQueryParam;
import org.example.pojo.PageResult;
import org.example.service.ClazzService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
public class ClazzServiceImpl implements ClazzService {


    @Autowired
    private ClazzMapper clazzMapper;
    /**
     * 分页查询班级数据
     * @param clazzQueryParam 查询参数
     * @return 分页查询结果
     */
    @Override
    public PageResult<Clazz> list(ClazzQueryParam clazzQueryParam) {
        // 1.分页参数：ClazzQueryParam 自带默认值，但查询串写成 page= 时绑定结果是 null，
        //   这里统一兜底并限制上限，与员工、学员、课程模块保持一致
        Integer page = clazzQueryParam.getPage() == null ? 1 : clazzQueryParam.getPage();
        Integer pageSize = clazzQueryParam.getPageSize() == null ? 10 : clazzQueryParam.getPageSize();
        if (page < 1 || pageSize < 1 || pageSize > 100) {
            throw new ClazzException("页码必须大于等于1，每页数量必须在1到100之间");
        }
        clazzQueryParam.setPage(page);
        clazzQueryParam.setPageSize(pageSize);
        //2.设置分页参数
        PageHelper.startPage(page, pageSize);
        //3.查询班级数据
        List<Clazz> clazzList = clazzMapper.list(clazzQueryParam);
        //4.封装成分页结果数据
        PageInfo<Clazz> p = new PageInfo<>(clazzList);
        return new PageResult<Clazz>(p.getTotal(),p.getList());

    }

    /**
     * 添加班级
     * @param clazz 添加的班级数据
     */
    @Override
    public void add(Clazz clazz) {
        //1.必填校验：name 是表中唯一的非空字段，缺失或超长原本会变成 SQL 报错
        String name = clazz.getName() == null ? null : clazz.getName().trim();
        if (name == null || name.isEmpty() || name.length() > 100) {
            throw new ClazzException("班级名称去除首尾空格后长度必须为1到100");
        }
        clazz.setName(name);
        if (clazz.getRoom() != null && clazz.getRoom().length() > 100) {
            throw new ClazzException("教室名称不能超过100个字符");
        }
        //2.添加时间
        clazz.setCreateTime(LocalDateTime.now());
        clazz.setUpdateTime(LocalDateTime.now());
        log.info("完整的添加班级，参数：{}", clazz);
        //3.调用mapper
        clazzMapper.add(clazz);
    }

    /**
     * 查询班级数据
     * @param id 查询的班级id
     * @return 查询的班级数据
     */
    @Override
    public Clazz getInfo(Integer id) {
       return clazzMapper.getInfo(id);

    }

    /**
     * 修改班级数据
     * @param clazz 修改的班级数据
     */
    @Override
    public void update(Clazz clazz) {
        //1.更新时间
        clazz.setUpdateTime(LocalDateTime.now());
        log.info("修改班级数据，参数：{}", clazz);
        clazzMapper.update(clazz);
    }

    /**
     * 删除班级数据
     * @param id 删除的班级id
     */
    @Override
    public void delete(Integer id) {
        //1.检查该班级下面是否存在学生，存在就抛出异常
        log.info("删除班级数据，参数：{}", id);
        if (clazzMapper.getStudentCount(id) > 0){
            throw new DeletionNotAllowedException("该班级下有学生，不能删除");
        }
        //2.不存在就调用mapper
        clazzMapper.delete(id);
    }

    /*
    查询所有班级数据
     */
    @Override
    public List<Clazz> listAll() {
        return clazzMapper.listAll();
    }
}
