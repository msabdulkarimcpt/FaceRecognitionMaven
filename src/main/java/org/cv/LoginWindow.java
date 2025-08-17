package org.cv;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

public class LoginWindow extends JFrame {

    /**
	 * Launch the application.
	 */
	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					LoginWindow frame = new LoginWindow();
					frame.setVisible(true);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
	}

	/**
	 * Create the frame.
	 */
	public LoginWindow() {
		super("Face Recognition Login");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setBounds(100, 100, 300, 300);
		
		//setLocation(500, 250);
		setResizable(false);
        JPanel contentPane = new JPanel();
		contentPane.setBorder(new EmptyBorder(20, 20, 20, 20));
		setContentPane(contentPane);
		SpringLayout sl_contentPane = new SpringLayout();
		contentPane.setLayout(sl_contentPane);
		
		int x=(Toolkit.getDefaultToolkit().getScreenSize().width  - getSize().width) / 2;
		int y=(Toolkit.getDefaultToolkit().getScreenSize().height - getSize().height) / 2;
		setLocation(x,y); 
		
		JLabel lblHi = new JLabel("Hi");
		sl_contentPane.putConstraint(SpringLayout.NORTH, lblHi, 10, SpringLayout.NORTH, contentPane);
		sl_contentPane.putConstraint(SpringLayout.WEST, lblHi, 10, SpringLayout.WEST, contentPane);
		contentPane.add(lblHi);
		
		JLabel lblFacerecapp = new JLabel("Face Recognition App");
		sl_contentPane.putConstraint(SpringLayout.NORTH, lblFacerecapp, 6, SpringLayout.SOUTH, lblHi);
		sl_contentPane.putConstraint(SpringLayout.WEST, lblFacerecapp, 0, SpringLayout.WEST, lblHi);
		contentPane.add(lblFacerecapp);
		
		JLabel lblWelcomeToSecure = new JLabel("Welcome back, please login.");
		sl_contentPane.putConstraint(SpringLayout.NORTH, lblWelcomeToSecure, 6, SpringLayout.SOUTH, lblFacerecapp);
		sl_contentPane.putConstraint(SpringLayout.WEST, lblWelcomeToSecure, 0, SpringLayout.WEST, lblHi);
		contentPane.add(lblWelcomeToSecure);
		
		
		JLabel lblUsername = new JLabel("UserName");
		sl_contentPane.putConstraint(SpringLayout.NORTH, lblUsername, 16, SpringLayout.SOUTH, lblWelcomeToSecure);
		sl_contentPane.putConstraint(SpringLayout.WEST, lblUsername, 0, SpringLayout.WEST, lblWelcomeToSecure);
		contentPane.add(lblUsername);
		
		JTextField txtfldUsername = new JTextField(20);
		sl_contentPane.putConstraint(SpringLayout.NORTH, txtfldUsername, 6, SpringLayout.SOUTH, lblUsername);
		sl_contentPane.putConstraint(SpringLayout.WEST, txtfldUsername, 0, SpringLayout.WEST, lblUsername);
		contentPane.add(txtfldUsername);
		
		JLabel lblPassword = new JLabel("Password");
		sl_contentPane.putConstraint(SpringLayout.NORTH, lblPassword, 16, SpringLayout.SOUTH, txtfldUsername);
		sl_contentPane.putConstraint(SpringLayout.WEST, lblPassword, 0, SpringLayout.WEST, txtfldUsername);
		contentPane.add(lblPassword);
		
		JPasswordField pwdfldPassword = new JPasswordField(20);
		sl_contentPane.putConstraint(SpringLayout.NORTH, pwdfldPassword, 6, SpringLayout.SOUTH, lblPassword);
		sl_contentPane.putConstraint(SpringLayout.WEST, pwdfldPassword, 0, SpringLayout.WEST, lblPassword);
		contentPane.add(pwdfldPassword);
		
		JButton okButton = new JButton("Login");
		okButton.requestFocus();
		sl_contentPane.putConstraint(SpringLayout.NORTH, okButton, 16, SpringLayout.SOUTH, pwdfldPassword);
		sl_contentPane.putConstraint(SpringLayout.WEST, okButton, -75, SpringLayout.EAST, pwdfldPassword);
		contentPane.add(okButton);
		contentPane.getRootPane().setDefaultButton(okButton);
		okButton.addActionListener(new ActionListener() {
			
			@Override
			public void actionPerformed(ActionEvent arg0) {
				String pass = new String(pwdfldPassword.getPassword());
				if(txtfldUsername.getText().equals("") || txtfldUsername.getText().equals(null))
				{
						
							JOptionPane.showMessageDialog(null, "Username field is blank");
				
				}
				else if(pass.equals(""))
				{
						
							JOptionPane.showMessageDialog(null, "Password field is blank");
				}
				else
				{
				
				try{  
					Class.forName("com.mysql.cj.jdbc.Driver"); 
					
					Connection con=DriverManager.getConnection("jdbc:mysql://localhost:3306/facerec","root","Mysql@123");
					Statement stmt=con.createStatement();  
					ResultSet rs=stmt.executeQuery("select * from userlogin where username like '"+txtfldUsername.getText()+"'");  
					if(rs.next())
					{
					if(txtfldUsername.getText().equals(rs.getString(1)))
					{
							//String pass = new String(pwdfldPassword.getPassword());
							if(pass.equals(rs.getString(2)))
							{
								//JOptionPane.showMessageDialog(null, "Correct");
								EventQueue.invokeLater(new Runnable()
							    {
							      public void run()
							      {
							        FaceMainFrame mainFrame = new FaceMainFrame();
							        mainFrame.setVisible(true);
							        mainFrame.setLocationRelativeTo(null);
							      }
							    });
								
								//new FaceMainFrame();
							}
							else
							{
								JOptionPane.showMessageDialog(null, "Wrong Username or Password");
							}
					}
					else
					{
						JOptionPane.showMessageDialog(null, "Wrong Username or Password");
					}
					}
					else
					{
						JOptionPane.showMessageDialog(null, "Wrong Username or Password");
					}
					

					con.close();  
					}catch(Exception e){ System.out.println(e);}  
					 
				
				}
			}
		});
		
	}
}
