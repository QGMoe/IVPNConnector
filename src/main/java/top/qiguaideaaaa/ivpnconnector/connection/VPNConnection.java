package top.qiguaideaaaa.ivpnconnector.connection;

import top.qiguaideaaaa.ivpnconnector.ProgramSetting;
import top.qiguaideaaaa.ivpnconnector.SystemLogManager;
import top.qiguaideaaaa.base.win32.cmd.CommandRunner;
import top.qiguaideaaaa.base.network.PingTool;
import top.qiguaideaaaa.log.logger.Logger;

import java.net.UnknownHostException;

public final class VPNConnection {
    private static final Logger logger = SystemLogManager.getLogger("VPNConnection");
    private static ProgramSetting programSetting;
    private int pingFailedTimes = 0;
    public void init(ProgramSetting setting){
        programSetting = setting;
    }
    public void connect(){
        if(programSetting.isEnableManualWireGuardConnector()) manualWireGuardConnect();
        else ivpnClientConnect();
    }
    public void ivpnClientConnect(){
        IVPNConnectionTask task = new IVPNConnectionTask(programSetting.getServerEntries(), programSetting.getPrimaryProtocol(),programSetting.getPrimaryPort());
        task.setWaitConnectingTime(programSetting.getWaitingConnectingTime());
        task.setSecondaryPorts(programSetting.getSecondaryPorts());
        task.getCommandBuilder().enableIPV6(programSetting.isEnableIPv6())
                .setV2rayType(programSetting.getV2rayType())
                .setCustomDNS(programSetting.getCustomDNS())
                .setCustomMTU(programSetting.getCustomMTU())
                .firewallOff(programSetting.isNotEnableFirewall())
                .enableV2ray(programSetting.isEnableV2ray())
                .setIVPNLocation(programSetting.getIvpnCilLocation());
        task.connect();
        programSetting.setPrimaryPort(task.getConnectablePort());
        printConnectionInformation();
    }
    public void manualWireGuardConnect(){
        WireguardConnectionTask task = new WireguardConnectionTask(programSetting.getServerEntries(),programSetting.getPrimaryProtocol(),programSetting.getPrimaryPort());
        task.setSecondaryPorts(programSetting.getSecondaryPorts());
        task.getConnectionFileBuilder().setIPAddress(programSetting.getWireguardIPAddress())
                .setAuthPrivateKey(programSetting.getWireguardPrivateKey());
        task.connect();
        programSetting.setPrimaryPort(task.getConnectablePort());
        printConnectionInformationForWireGuard();
    }
    public void printConnectionInformation(){
        CommandRunner runner = new CommandRunner("ivpn status");
        runner.run();
        logger.info(runner.getResult());
    }
    public void printConnectionInformationForWireGuard(){
        CommandRunner runner = new CommandRunner("wg show");
        runner.run();
        logger.info(runner.getResult());
    }
    public boolean isConnected(){
        boolean isReach = false;
        final long lag;
        try {
            PingTool ping = new PingTool(programSetting.getServerUsedToBeCheckedConnection());
            isReach = ((lag = ping.multiRun(4))>=0);
            logger.trace("Status: %s ,ping %d ms",programSetting.getServerUsedToBeCheckedConnection(),lag);
        } catch (UnknownHostException e) {
            logger.warn("Ping failed: can't solved %s",programSetting.getServerUsedToBeCheckedConnection());
        } catch (Exception e) {
            logger.error("Ping failed:",e);
        }
        if(isReach) pingFailedTimes = 0;
        else pingFailedTimes++;
        if(pingFailedTimes < programSetting.getReconnectionTrigger()) return true;
        pingFailedTimes = 0;
        return false;
    }
}
