import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;

class LinkRenderer extends DefaultTableCellRenderer {
    public LinkRenderer() {
        super();
        setForeground(Color.BLUE);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
        super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        setText("<html><u>" + value + "</u></html>");
        return this;
    }
}
