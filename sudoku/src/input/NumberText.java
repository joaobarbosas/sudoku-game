package input;

import java.awt.Color;
import java.awt.Dimension;

import java.awt.Font;

import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import service.EventEnum;
import service.EventListener;

import model.Space;

public class NumberText extends JTextField implements EventListener {

	private final Space space;

	public NumberText(final Space space) {
		this.space = space;
		var dimension = new Dimension(50, 50);
		this.setSize(dimension);
		this.setPreferredSize(dimension);
		this.setVisible(true);
		this.setFont(new Font("Arial", Font.PLAIN, 20));
		this.setHorizontalAlignment(CENTER);
		this.setDocument(new NumberTextLimit());
		this.setEditable(!space.isFixed());
	
        if (space.isFixed()) {
            this.setText(space.getActual().toString());
            this.setFont(new Font("Arial", Font.BOLD, 22)); 
            this.setForeground(Color.BLACK);
            this.setEditable(false);
        } else {
            this.setFont(new Font("Arial", Font.PLAIN, 20));
            this.setForeground(Color.BLUE);
        }


		this.getDocument().addDocumentListener(new DocumentListener() {

			@Override
			public void removeUpdate(DocumentEvent e) {
				changeSpace();

			}

			@Override
			public void insertUpdate(DocumentEvent e) {
				// TODO Auto-generated method stub
				changeSpace();
			}

			@Override
			public void changedUpdate(DocumentEvent e) {
				// TODO Auto-generated method stub
				changeSpace();
			}

			private void changeSpace() {
				if (getText().isEmpty()) {
					space.clearSpace();
					return;
				}
				space.setActual(Integer.parseInt(getText()));
			}
		});
	}

	@Override
	public void update(EventEnum eventType) {
		if (eventType.equals(EventEnum.CLEAR_SPACE) && (this.isEnabled())) {
			this.setText("");
		}
	}

}
