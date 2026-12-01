package top.qiguaideaaaa.ivpnconnector.server;

public class ServerEntry {
    public final String serverAddress;
    public final int port;
    private String publicAuthKey;

    public ServerEntry(String serverAddress, int port) {
        this.serverAddress = serverAddress;
        this.port = port;
    }

    public boolean isPortFixed(){
        return port>-1;
    }
    public void setPublicAuthKey(String newPublicAuthKey){
        publicAuthKey = newPublicAuthKey;
    }
    public String getPublicAuthKey() {
        return publicAuthKey;
    }

    @Override
    public String toString() {
        return serverAddress+(isPortFixed()?":"+port:"");
    }
}
