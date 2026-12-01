package top.qiguaideaaaa.ivpnconnector.connection;

import javafx.concurrent.Task;
import top.qiguaideaaaa.ivpnconnector.SystemLogManager;
import top.qiguaideaaaa.ivpnconnector.server.ServerEntry;
import top.qiguaideaaaa.ivpnconnector.util.NetworkUtil;
import top.qiguaideaaaa.base.win32.cmd.CommandRunner;
import top.qiguaideaaaa.log.logger.Logger;

import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.List;

//import static top.qiguaideaaaa.ivpnfirewallmanager.connecthelper.ConnectHelperI18n.*;
public class IVPNConnectionTask extends Task<Boolean> implements ConnectionTask{
    public static final Logger logger = SystemLogManager.getLogger("VPN Connection Task");
    /*
     * Public Field Area
     */
    public final List<ServerEntry> serverEntries;
    public final Protocol protocol;
    /*
     * Private Field Area
     */
    private final IVPNConnectionCommandBuilder commandBuilder;
    private final boolean isTask;
    private int waitConnectingTime = -1;
    private final int port;
    private int connectablePort = -1;
    private List<Integer> secondaryPorts = new ArrayList<>();
    private final List<Integer> usedPorts = new ArrayList<>();
    /*
     Construct
     */
    public IVPNConnectionTask(List<ServerEntry> entries, Protocol protocol,int port){
        this(entries,protocol,port,false);
    }
    public IVPNConnectionTask(List<ServerEntry> entries,Protocol protocol,int port,boolean isTask){
        this.serverEntries = entries;
        this.protocol = protocol;
        this.port = port;
        commandBuilder  = new IVPNConnectionCommandBuilder();
        this.isTask = isTask;
    }
    /*
    Connection
     */
    @Override
    public void connect(){
        CommandRunner runner;
        boolean succeeded;
        String command;
        ServerEntry nextServer = getRandomServerEntry();
        int nowConnectingPort,nextConnectingPort = port;
        if(nextServer.isPortFixed()){
            secondaryPorts.add(0,port);
            nextConnectingPort = nextServer.port;
        }
        commandBuilder.setServerHost(nextServer)
                .setPort(nextConnectingPort)
                .setProtocol(protocol);

        do{
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                logger.warn("Connecting stopped:",e);
                return;
            }

            command = commandBuilder.get();
            logger.debug("Switch to server %s",nextServer).info("Connecting: "+command);

            nowConnectingPort = nextConnectingPort;
            if(!usedPorts.contains(nowConnectingPort)) usedPorts.add(nowConnectingPort);
            if(usedPorts.size()>100) usedPorts.remove(0);

            nextServer = getRandomServerEntry();
            commandBuilder.setServerHost(nextServer);
            if(!nextServer.isPortFixed()) commandBuilder.setPort(nextConnectingPort = getConnectingPort());
            else nextConnectingPort = nextServer.port;

            runner = new CommandRunner(command);
            if(waitConnectingTime >=0) runner.setWaitTime(waitConnectingTime);
            runner.addFileNotDeletedEventListener(file -> {
                CommandRunner disconnect = new CommandRunner("ivpn disconnect");
                disconnect.run();
                try {
                    file.delete();
                }catch (Exception e){
                    logger.error(e);
                }
            });
            succeeded = runner.run();

            if(runner.isSucceeded()){
                logger.info("Checking Network Connection");
                boolean isGoogleReachable= false;
                long lag = -1;
                try {
                    isGoogleReachable = (lag = NetworkUtil.pingGoogle(1,4,500)) >0;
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
            }else{
                logger.warn("Can't connect to %s,try again",nextServer);
            }
        }while (!succeeded);
        this.connectablePort = nowConnectingPort;
        succeeded();
    }
    /*
    Task Method
     */
    @Override
    protected Boolean call() {
        updateValue(true);
        this.connect();
        updateValue(false);
        return getValue();
    }

    @Override
    protected void updateMessage(String message) {
        if(!isTask) return;
        super.updateMessage(message);
    }

    @Override
    protected void succeeded() {
        if(!isTask) return;
        super.succeeded();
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
    /*
     * Getter
     */
    @Override
    public int getConnectablePort() {
        return connectablePort;
    }
    public IVPNConnectionCommandBuilder getCommandBuilder(){
        return this.commandBuilder;
    }
    /*
     * Setter
     */
    /**
     * 等待连接的时间，单位毫秒
     * @param newWaitConnectingTime 新的等待连接时间，设置为小于1则不限制连接时间
     */
    public void setWaitConnectingTime(int newWaitConnectingTime){
        this.waitConnectingTime = newWaitConnectingTime;
    }
    @Override
    public void setSecondaryPorts(List<Integer> secondaryPorts) {
        if(secondaryPorts == null) return;
        this.secondaryPorts = secondaryPorts;
    }
}
