package com.ai.mayaaicodeai.service;

import jakarta.servlet.http.HttpServletResponse;

/**
 * @author 小曾
 * @version 1.0
 * @className ProjectDownloadService
 * @since 1.0
 */
public interface ProjectDownloadService {

    /**
     * 将指定项目路径下的内容压缩为ZIP文件并下载
     *
     * @param projectPath      项目路径，指定需要压缩的项目根目录
     * @param downloadFileName 下载的文件名，生成的ZIP文件将以此命名
     * @param response         用于指定特殊的响应头
     */
    void downloadProjectAsZip(String projectPath , String downloadFileName, HttpServletResponse response);

}
