package view;

import controller.UserController;

import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;

public class LoginView extends JFrame {

    public LoginView() {

        setTitle("Login resto");
        setSize(400, 300);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        
        BackgroundPanel bg = new BackgroundPanel("/view/images/l.jpg");
        bg.setLayout(new GridBagLayout());
        setContentPane(bg);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);

      
        Color beigeClair = new Color(245, 245, 220);

        JTextField txtNom = new JTextField(15);
        JPasswordField txtPass = new JPasswordField(15);



        JButton btn = new JButton("Connexion");

        btn.setBackground(beigeClair);
        btn.setForeground(Color.DARK_GRAY);
        btn.setBorder(BorderFactory.createLineBorder(beigeClair, 2));
        btn.setFocusPainted(false);
        btn.setOpaque(true);

       
    
        gbc.gridx = 0; gbc.gridy = 0;
        bg.add(new JLabel("Nom:"), gbc);

        gbc.gridx = 1;
        bg.add(txtNom, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        bg.add(new JLabel("Mot de passe:"), gbc);

        gbc.gridx = 1;
        bg.add(txtPass, gbc);





        gbc.gridx = 1; gbc.gridy = 3;
        bg.add(btn, gbc);

        
        UserController uc = new UserController();

        btn.addActionListener(e -> {

            String name = txtNom.getText();
            String pass = new String(txtPass.getPassword());

            if (uc.login(name, pass)) {

                String role = uc.getRole();

                if (role.equals("CLIENT")) new ClientView().setVisible(true);
                if (role.equals("SERVEUR")) new ServeurView().setVisible(true);
                if (role.equals("CUISINIER")) new CuisinierView().setVisible(true);

                dispose();

            } else {
                JOptionPane.showMessageDialog(this, "Login incorrect");
            }
        });
    }

    public static void main(String[] args) {
        new LoginView().setVisible(true);
    }
}