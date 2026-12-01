package top.qiguaideaaaa.ivpnconnector.util;

import top.qiguaideaaaa.base.win32.cmd.CommandRunner;
import top.qiguaideaaaa.log.LogLevel;

public final class CommonUtil {
    private CommonUtil(){}
    public static boolean isIVPNInstalled(String location){
        CommandRunner runner = new CommandRunner(location);
        runner.setRecordLogLevel(LogLevel.TRACE);
        runner.run();
        return runner.isSucceeded();
    }
    public static boolean sleep(int time){
        try {
            Thread.sleep(time);
        } catch (InterruptedException e) {
            return true;
        }
        return false;
    }
}
