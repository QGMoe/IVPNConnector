package top.qiguaideaaaa.ivpnconnector.connection;

import top.qiguaideaaaa.ivpnconnector.server.ServerEntry;
import top.qiguaideaaaa.ivpnconnector.server.VPNServer;

import java.io.*;

public class WireguardConnectionFileBuilder {
    public static final String INTERFACE_NAME = "WG_Connector";
    public static final String fileContent = """
[Interface]
PrivateKey = %s
Address = %s
DNS = 172.16.0.1

[Peer]
PublicKey = %s
AllowedIPs = 0.0.0.0/1, 128.0.0.0/1, ::/1, 8000::/1
Endpoint = %s:%d
                """;
    private int port;
    private ServerEntry serverEntry;
    private String serverIP;
    private String authPrivateKey;
    private String ipAddress;
    private String serverPublicKey;
    public WireguardConnectionFileBuilder setPort(int newPort){
        port = newPort;
        return this;
    }
    public WireguardConnectionFileBuilder setServerHost(ServerEntry newServerEntry){
        serverEntry = newServerEntry;
        VPNServer server = VPNServer.findServer(newServerEntry.serverAddress.split("\\.")[0]);
        if(server == null) throw new IllegalArgumentException("Couldn't get Information of Server %s".formatted(newServerEntry.toString()));
        serverPublicKey = server.PUBLIC_KEY;
        serverIP = server.IP;
        return this;
    }
    public WireguardConnectionFileBuilder setAuthPrivateKey(String authPrivateKey){
        this.authPrivateKey = authPrivateKey;
        return this;
    }
    public WireguardConnectionFileBuilder setIPAddress(String newIPAddress){
        ipAddress = newIPAddress;
        return this;
    }
    public String getFileLocation() throws IOException {
        File connectionProfile = new File(INTERFACE_NAME +".conf");
        connectionProfile.delete();
        connectionProfile.createNewFile();
        BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(connectionProfile)));
        writer.write(fileContent.formatted(authPrivateKey,ipAddress,serverPublicKey, serverIP,port));
        writer.flush();
        writer.close();
        return "\""+connectionProfile.getAbsolutePath()+"\"";
    }
}
