package top.qiguaideaaaa.ivpnconnector.config;

public final class ProgramConfigEnum {
    public final static ConfigEnum CONNECTION_CHECK_PERIOD = new ConfigEnum("Check Period",ConfigNode.PROGRAM_CHECKING,60000,Integer.class,"How long should program check internet connection");
    public final static ConfigEnum RECONNECTION_TRIGGER = new ConfigEnum("Reconnection Trigger",ConfigNode.PROGRAM_CHECKING,3,Integer.class,"After how many times of failed ping , IVPN Connector will reconnect the VPN.");
    public final static ConfigEnum SERVER_USED_TO_BE_CHECKED = new ConfigEnum("Server Used to Be Checked",ConfigNode.PROGRAM_CHECKING,"www.google.com",String.class,"Set the server you will use to check the VPN Connection.");
    public final static ConfigEnum LOGGER_LEVEL = new ConfigEnum("Log Level",ConfigNode.PROGRAM,"INFO",String.class,"Up to what Log Level that program should print. Values: FATAL, ERROR, WARN, INFO, DEBUG, TRACE.");
    public final static ConfigEnum IVPN_INSTALLED_LOCATION = new ConfigEnum("IVPN Command-line Interface Location",ConfigNode.PROGRAM,"ivpn",String.class,
            "Where does IVPN Command-line Interface program file located. Keep default to use command-line 'ivpn' to call Command-line Interface.");
    private ProgramConfigEnum(){}
}
