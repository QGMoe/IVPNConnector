package top.qiguaideaaaa.ivpnconnector.logger;

public enum ConsoleColor {
    RED(31),
    GREEN(32),
    YELLOW(33),
    BLUE(34),
    PURPLE(35),
    CYAN(36),
    WHITE(37),
    BLACK(30);
    public final int value;
    ConsoleColor(int value){
        this.value = value;
    }
}
