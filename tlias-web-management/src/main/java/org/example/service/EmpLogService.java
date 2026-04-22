package org.example.service;


import org.example.pojo.EmpLog;

public interface EmpLogService {
    /**
     * 保存员工日志
     * @param empLog
     */

    public void insertLog(EmpLog empLog);

}
