package com.itheima.system.student.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.itheima.common.exception.BizException;
import com.itheima.common.result.ResultCode;
import com.itheima.common.security.DataScope;
import com.itheima.system.clazz.entity.Clazz;
import com.itheima.system.clazz.mapper.ClazzMapper;
import com.itheima.system.student.mapper.StudentMapper;
import com.itheima.common.result.PageResult;
import com.itheima.system.student.entity.Student;
import com.itheima.system.student.dto.StudentPageQueryDTO;
import com.itheima.system.student.service.StudentService;
import com.itheima.system.student.vo.StudentVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


@Service
public class StudentServiceImpl implements StudentService {

    @Autowired
    private StudentMapper studentMapper;

    @Autowired
    private ClazzMapper clazzMapper;


    @Override
    public PageResult<StudentVO> page(StudentPageQueryDTO studentPageQueryDTO) {
        // 老师只能看自己班的学生；管理员/咨询师为 null，不限制
        studentPageQueryDTO.setTeacherId(DataScope.teacherId());
        PageHelper.startPage(studentPageQueryDTO.getPage(), studentPageQueryDTO.getPageSize());
        Page<Student> studentPage = (Page<Student>) studentMapper.list(studentPageQueryDTO);
        List<Student> studentPageResult = studentPage.getResult();
        List<StudentVO> studentVOList = new ArrayList<>(studentPageResult.size());
        studentPageResult.forEach(student -> {
            StudentVO studentVO = new StudentVO();
            BeanUtils.copyProperties(student, studentVO);
            studentVOList.add(studentVO);
        });
        return new PageResult<>(studentPage.getTotal(), studentVOList);
    }

    @Override
    public Student getById(Integer id) {
        Student student = studentMapper.getById(id);
        if (student != null) {
            checkClazzAccess(student.getClazzId());
        }
        return student;
    }

    @Override
    public void save(Student student) {
        checkClazzAccess(student.getClazzId());
        student.setUpdateTime(LocalDateTime.now());
        student.setCreateTime(LocalDateTime.now());
        studentMapper.add(student);
    }

    @Override
    public void update(Student student) {
        Student old = studentMapper.getById(student.getId());
        if (old == null) {
            throw new BizException(ResultCode.PARAM_ERROR, "学生不存在：" + student.getId());
        }
        checkClazzAccess(old.getClazzId());
        // 如果要把学生调到别的班，新班级也必须是自己的班
        if (student.getClazzId() != null) {
            checkClazzAccess(student.getClazzId());
        }
        student.setUpdateTime(LocalDateTime.now());
        studentMapper.update(student);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void handleViolation(Integer id, Integer score) {
        Student student = studentMapper.getById(id);
        if (student == null) {
            throw new BizException(ResultCode.PARAM_ERROR, "学生不存在：" + id);
        }
        checkClazzAccess(student.getClazzId());
        Short violationCount = student.getViolationCount();
        Short violationScore = student.getViolationScore();
        student.setViolationCount(++violationCount);
        student.setViolationScore((short) (violationScore + score));
        student.setUpdateTime(LocalDateTime.now());
        studentMapper.update(student);
    }

    /**
     * 老师只能操作自己带的班；管理员/咨询师不限制。
     */
    private void checkClazzAccess(Integer clazzId) {
        Integer teacherId = DataScope.teacherId();
        if (teacherId == null) {
            return;
        }
        Clazz clazz = clazzId == null ? null : clazzMapper.getById(clazzId);
        if (clazz == null || !teacherId.equals(clazz.getMasterId())) {
            throw new BizException(ResultCode.PARAM_ERROR, "无权访问该班级的数据");
        }
    }
}
