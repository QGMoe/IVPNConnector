package top.qiguaideaaaa.ivpnconnector;

import com.sun.jna.platform.win32.Kernel32;
import com.sun.jna.platform.win32.WinNT;
import top.qiguaideaaaa.ivpnconnector.connection.VPNConnection;
import top.qiguaideaaaa.ivpnconnector.util.CommonUtil;
import top.qiguaideaaaa.log.LogLevel;
import top.qiguaideaaaa.log.logger.Logger;
import top.qiguaideaaaa.base.win32.tool.Win32Tools;

import java.io.File;

public final class MainApplication {
    public static final String VERSION = "1.1.3";
    private static final Logger logger = SystemLogManager.getLogger();
    private static final String MUTEX_NAME = "IVPNConnector";
    private static WinNT.HANDLE mutex = null;
    private static ProgramSetting programSetting;
    private static final VPNConnection vpnConnection = new VPNConnection();
    public static void main(String[] args) {
        try{
            initialise();
            run();
            normalExit();
        }catch (Exception e){
            logger.fatal(e);
            exit(10000,-1);
        }
    }
    private static void run(){
        do {
            logger.trace("Running network checking");
            if (!vpnConnection.isConnected()) {
                logger.info("Found not connected");
                vpnConnection.connect();
            }
        } while (!CommonUtil.sleep(programSetting.getConnectionCheckPeriod()));
    }
    private static void initialise(){
        if(!getMutex()){
            logger.error("Another IVPN Connector Instance is running.");
            exit(10000,-1);
        }
        SystemLogManager.setRecordLogLevel(LogLevel.DEBUG);
        SystemLogManager.initLogRecordFile(new File("log.log"));
        try {
            ConfigManager.initialise();
        }catch (Exception e){
            logger.fatal("Couldn't load Config File",e);
            exit(10000,-1);
        }
        SystemLogManager.setRecordLogLevel(ConfigManager.getLogLevel());
        programSetting = new ProgramSetting();
        vpnConnection.init(programSetting);
        ConfigManager.saveConfig();
        if(!programSetting.isEnableManualWireGuardConnector() && !initialiseIVPN()) exit(10000,-1);
        if(programSetting.isEnableManualWireGuardConnector())
            logger.info("IVPN Connector For Manual WireGuard is enabled");
        logger.info("Welcome to IVPN Connector %s", VERSION);
    }
    private static boolean initialiseIVPN(){
        if(CommonUtil.isIVPNInstalled(programSetting.getIvpnCilLocation())) return true;
        logger.fatal("Couldn't found IVPN. Please add your ivpn to Environment Variables or configure IVPN installed location in configuration file.");
        return false;
    }
    private static boolean getMutex(){
        mutex = Win32Tools.getMutex(MUTEX_NAME);
        return mutex !=null;
    }
    private static void normalExit(){
        ConfigManager.saveConfig();
        Kernel32.INSTANCE.ReleaseMutex(mutex);
    }

    /**
     * 退出 IVPN Connector
     * @param waitTime 等待时间
     * @param status 状态
     */
    static void exit(int waitTime,int status){
        CommonUtil.sleep(waitTime);
        System.exit(status);
    }

}
