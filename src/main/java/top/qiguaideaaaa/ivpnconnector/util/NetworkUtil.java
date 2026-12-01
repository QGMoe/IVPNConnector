package top.qiguaideaaaa.ivpnconnector.util;

import top.qiguaideaaaa.ivpnconnector.SystemLogManager;
import top.qiguaideaaaa.base.network.PingTool;
import top.qiguaideaaaa.log.logger.Logger;

import java.net.UnknownHostException;

public final class NetworkUtil {
    private static final Logger logger = SystemLogManager.getLogger("Network Util");
    private NetworkUtil(){}

    /**
     * Ping Google服务器
     * @return 延迟,单位毫秒
     * @param pingTimesEach 每次ping执行多少次
     * @param retryTimes 若失败,重复多少次
     * @param waitTimeToPing 等待多少毫秒开始Ping
     * @throws InterruptedException 线程被中断
     * @throws UnknownHostException DNS无法解析
     */
    public static long pingGoogle(int retryTimes,int pingTimesEach,int waitTimeToPing) throws InterruptedException, UnknownHostException {
        long lag = -1;
        Thread.sleep(waitTimeToPing);
        PingTool ping = new PingTool("www.google.com");
        while (retryTimes>0){
            try{
                lag = ping.multiRun(pingTimesEach);
                break;
            } catch (Exception e) {
                logger.warn("Ping error:",e);
            }finally {
                retryTimes--;
            }
        }
        return lag;
    }
}
