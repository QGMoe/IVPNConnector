package top.qiguaideaaaa.ivpnconnector;

import top.qiguaideaaaa.ivpnconnector.logger.ColorConsoleLogPanel;
import top.qiguaideaaaa.log.LogLevel;
import top.qiguaideaaaa.log.logger.Logger;
import top.qiguaideaaaa.log.logger.redirect.RedirectPrefixLogger;
import top.qiguaideaaaa.log.factory.ILoggerFactory;
import top.qiguaideaaaa.log.factory.LoggerFactory;
import top.qiguaideaaaa.log.factory.QiguaiLoggerFactory;
import top.qiguaideaaaa.log.list.ArrayLogList;
import top.qiguaideaaaa.log.panel.FileLogPanel;
import top.qiguaideaaaa.log.prefix.LogPrefix;
import top.qiguaideaaaa.log.prefix.SystemLogPrefix;

import java.io.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

public final class SystemLogManager {
    public static final String SYSTEM_NAME = "Core";
    private static final Logger logger = LoggerFactory.getLogger(SYSTEM_NAME);
    private static SystemLogPrefix systemLogPrefix;
    static {
        LogPrefix prefix = logger.getLogPrefix();
        if(prefix instanceof SystemLogPrefix){
            systemLogPrefix = (SystemLogPrefix) prefix;
        }else systemLogPrefix = new SystemLogPrefix(SYSTEM_NAME);
        ILoggerFactory factory = LoggerFactory.getILoggerFactory();
        if(factory instanceof QiguaiLoggerFactory){
            factory.removeLogPanel(((QiguaiLoggerFactory) factory).getDefaultLogPanel());
            factory.addLogPanel(new ColorConsoleLogPanel(new ArrayLogList()));
        }else{
            logger.warn("Using an unknown Log System Provider");
        }

    }
    private SystemLogManager(){}
    private static void compressEarlierLogRecordFile(File logFile){
        SimpleDateFormat sdf = new SimpleDateFormat();
        sdf.applyPattern("yyyy-MM-dd-HH-mm-ss");
        String nowTime = sdf.format(new Date());
        File logDirectory = new File("./log");
        if(!logDirectory.isDirectory()){
            if(!logDirectory.mkdir()){
                logger.warn("Couldn't create log directory");
                return;
            }
        }
        File compressFile = new File("./log/"+nowTime+".log.zip");
        InputStream input = null;
        ZipOutputStream zipOutput = null;
        try {
            if(!compressFile.exists()) compressFile.createNewFile();
            input = new FileInputStream(logFile);
            zipOutput = new ZipOutputStream(new FileOutputStream(compressFile));
            zipOutput.putNextEntry(new ZipEntry(nowTime+".log"));
            int temp = 0;
            while ((temp = input.read())!= -1){
                zipOutput.write(temp);
            }
            input.close();
            zipOutput.close();
        } catch (IOException e) {
            logger.warn("Couldn't archive log file:",e);
        }finally {
            try {
                if(input != null) input.close();
                if(zipOutput != null) zipOutput.close();
            } catch (IOException e) {
                logger.warn("Couldn't close stream:",e);
            }
        }
    }
    public static void initLogRecordFile(File logFile){
        ILoggerFactory factory = LoggerFactory.getILoggerFactory();
        try{
            if(!logFile.exists()){
                logFile.createNewFile();
            }else{
                compressEarlierLogRecordFile(logFile);
            }
            FileLogPanel fileLogPanel = new FileLogPanel(new ArrayLogList(),logFile).open();
            factory.addLogPanel(fileLogPanel);
        }catch (IOException e){
            logger.error("Couldn't create Log File",e);
        }
    }
    public static Logger getLogger(String subSystem){
        return new RedirectPrefixLogger(logger,systemLogPrefix.getSubSystemPrefix(subSystem));
    }
    public static Logger getLogger(){
        return logger;
    }
    public static void setRecordLogLevel(LogLevel level){
        logger.setRecordLogLevel(level);
    }
}
