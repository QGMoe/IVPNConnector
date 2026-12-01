package top.qiguaideaaaa.ivpnconnector.logger;

import top.qiguaideaaaa.log.LogLevel;
import top.qiguaideaaaa.log.cell.LogCell;
import top.qiguaideaaaa.log.list.LogList;
import top.qiguaideaaaa.log.panel.AbstractLogPanel;

import java.util.HashMap;
import java.util.Map;

public class ColorConsoleLogPanel extends AbstractLogPanel {
    Map<LogLevel,ConsoleColor> consoleColorMap = new HashMap<>();
    public ColorConsoleLogPanel(LogList list) {
        super(list);
        consoleColorMap.put(LogLevel.TRACE,ConsoleColor.PURPLE);
        consoleColorMap.put(LogLevel.DEBUG,ConsoleColor.BLUE);
        consoleColorMap.put(LogLevel.INFO,ConsoleColor.WHITE);
        consoleColorMap.put(LogLevel.WARN,ConsoleColor.YELLOW);
        consoleColorMap.put(LogLevel.ERROR,ConsoleColor.RED);
        consoleColorMap.put(LogLevel.FATAL,ConsoleColor.RED);
    }

    @Override
    public boolean add(LogCell cell) {
        if(!super.add(cell)){
            return false;
        }
        String logContent = cell.getLogContent();
        ConsoleColor color = consoleColorMap.get(cell.getLogLevel());
        System.out.format("\33[%d;%dm%s\n\33[0;39m",color.value,10,logContent);
        //System.out.format("\33[%dm%s\n\33[0;39m",color.value,logContent);
        return true;
    }
}
