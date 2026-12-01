package top.qiguaideaaaa.ivpnconnector.connection;

import top.qiguaideaaaa.ivpnconnector.SystemLogManager;
import top.qiguaideaaaa.ivpnconnector.server.ServerEntry;
import top.qiguaideaaaa.ivpnconnector.util.NetworkUtil;
import top.qiguaideaaaa.base.win32.cmd.CommandRunner;
import top.qiguaideaaaa.log.logger.Logger;

import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class WireguardConnectionTask implements ConnectionTask{
    public static final Logger logger = SystemLogManager.getLogger("WireGuard Connection Task");
    /*
     * Public Field Area
     */
    public final List<ServerEntry> serverEntries;
    public final Protocol protocol;
    /*
     * Private Field Area
     */
    private final WireguardConnectionFileBuilder connectionFileBuilder;
    private final int port;
    private int connectablePort = -1;
    private List<Integer> secondaryPorts = new ArrayList<>();
    private final List<Integer> usedPorts = new ArrayList<>();
    public WireguardConnectionTask(List<ServerEntry> entries, Protocol protocol,int port){
        serverEntries = entries;
        this.protocol = protocol;
        this.port = port;
        connectionFileBuilder = new WireguardConnectionFileBuilder();
    }
    @Override
    public void connect() {
        String nowConnectedInterface = getNowConnectedInterface();
        CommandRunner runner;
        String command;
        ServerEntry nextServer = getRandomServerEntry();
        int nowConnectingPort,nextConnectingPort = port;
        if(nextServer.isPortFixed()){
            secondaryPorts.set(0,port);
            nextConnectingPort = nextServer.port;
        }
        connectionFileBuilder.setServerHost(nextServer)
                .setPort(nextConnectingPort);
        boolean succeeded;
        do{
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                logger.warn("Connecting stopped:",e);
                return;
            }
            if(nowConnectedInterface != null) new CommandRunner("wireguard /uninstalltunnelservice "+ nowConnectedInterface).run();

            nowConnectingPort = nextConnectingPort;
            if(!usedPorts.contains(nowConnectingPort)) usedPorts.add(nowConnectingPort);
            if(usedPorts.size()>100) usedPorts.remove(0);

            try {
                command = "wireguard /installtunnelservice "+connectionFileBuilder.getFileLocation();
                nowConnectedInterface = WireguardConnectionFileBuilder.INTERFACE_NAME;
            } catch (Exception e) {
                succeeded = false;
                nowConnectedInterface = null;
                logger.error("Connecting stopped because ",e);
                continue;
            }
            logger.debug("Switch to server %s",nextServer).info("Connecting:"+command);

            nextServer = getRandomServerEntry();
            connectionFileBuilder.setServerHost(nextServer);
            if(!nextServer.isPortFixed()) connectionFileBuilder.setPort(nextConnectingPort = getConnectingPort());
            else nextConnectingPort = nextServer.port;

            runner = new CommandRunner(command);
            succeeded = runner.run();

            if(runner.isSucceeded()){
                logger.info("Checking Network Connection");
                boolean isGoogleReachable= false;
                long lag = -1;
                try {
                    isGoogleReachable = (lag = NetworkUtil.pingGoogle(3,4,3000)) >0;
                } catch (UnknownHostException e) {
                    logger.warn("Can't solve dns");
                } catch (InterruptedException e) {
                    logger.error("Couldn't ping because thread error:",e);
                }
                if(isGoogleReachable){
                    logger.info("Connected. Ping %d",lag);
                    break;
                }else{
                    logger.info("No Network,try again");
                    succeeded = false;
                }
            }else logger.warn("Can't connect to %s,try again",nextServer);
        }while (!succeeded);
        connectablePort = nowConnectingPort;
    }
    /*
     Private Method Area
     */
    private ServerEntry getRandomServerEntry(){
        return serverEntries.get((int)(Math.random()*serverEntries.size()));
    }
    private int getConnectingPort(){
        int ansPort;
        do{
            if(!secondaryPorts.isEmpty()){
                ansPort = secondaryPorts.get(0);
                secondaryPorts.remove(0);
            }else {
                ansPort = ConnectionTask.getRandomPort();
            }
        }while (secondaryPorts.isEmpty() && usedPorts.contains(ansPort));
        return ansPort;
    }
    private String getNowConnectedInterface(){
        final String regex = "interface:\\s*(.*)";
        Pattern pattern = Pattern.compile(regex);
        CommandRunner runner = new CommandRunner("wg show");
        runner.run();
        if(!runner.isSucceeded()) return null;
        Matcher matcher = pattern.matcher(runner.getResult());
        String res = null;
        if(matcher.find()){
            res = matcher.group(1);
            res = res.trim();
            if(res.isEmpty()) res = null;
        }
        logger.trace("get now instance is %s",res==null?"":res);
        return res;
    }
    /*
     * Getter
     */
    @Override
    public int getConnectablePort() {
        return connectablePort;
    }
    public WireguardConnectionFileBuilder getConnectionFileBuilder(){
        return connectionFileBuilder;
    }
    /*
     * Setter
     */
    @Override
    public void setSecondaryPorts(List<Integer> secondaryPorts) {
        if(secondaryPorts == null) return;
        this.secondaryPorts = secondaryPorts;
    }
}
