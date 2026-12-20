package arayuz;

import bilesenler.ModernButon;
import bilesenler.Tema;
import model.OrganNakilUnitesi;
import model.UltraSogukAsiKapsulu;
import servis.TelemetriYoneticisi;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class KapsulEkleDiyalog extends JDialog {
    private TelemetriYoneticisi yonetici;

    private JComboBox<String> cmbTur;
    private JTextField txtKod;
    private JTextField txtIcerik;
    private JTextField txtSicaklik;
    private JTextField txtSarsinti;
    private JTextField txtKapakLimiti;

    public KapsulEkleDiyalog(JFrame ebeveyn, TelemetriYoneticisi yonetici) {
        super(ebeveyn, "Yeni Taşıyıcı Kapsül Kaydı", true);
        this.yonetici = yonetici;

        setSize(420, 360);
        setLocationRelativeTo(ebeveyn);
        setLayout(new BorderLayout(10, 10));

        JPanel formPaneli = new JPanel(new GridLayout(6, 2, 10, 12));
        formPaneli.setBorder(new EmptyBorder(18, 18, 10, 18));

        cmbTur = new JComboBox<>(new String[]{"Organ Nakil Ünitesi", "Ultra Soğuk Aşı Kapsülü"});
        txtKod = new JTextField();
        txtIcerik = new JTextField();
        txtSicaklik = new JTextField("4.0");
        txtSarsinti = new JTextField("2");
        txtKapakLimiti = new JTextField("3");

        txtKapakLimiti.setEnabled(false);

        cmbTur.addActionListener(e -> alanlariAyarla());

        formPaneli.add(new JLabel("Kapsül Türü:"));
        formPaneli.add(cmbTur);
        formPaneli.add(new JLabel("Kapsül Kodu (Örn: ORG-105):"));
        formPaneli.add(txtKod);
        formPaneli.add(new JLabel("Taşınan İçerik:"));
        formPaneli.add(txtIcerik);
        formPaneli.add(new JLabel("Başlangıç Sıcaklığı (°C):"));
        formPaneli.add(txtSicaklik);
        formPaneli.add(new JLabel("Sarsıntı Seviyesi (1-10):"));
        formPaneli.add(txtSarsinti);
        formPaneli.add(new JLabel("Max Kapak Açılma Limiti:"));
        formPaneli.add(txtKapakLimiti);

        add(formPaneli, BorderLayout.CENTER);

        JPanel butonPaneli = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 10));
        ModernButon btnKaydet = new ModernButon("Kapsülü Kaydet", Tema.ANA_MAVI);
        btnKaydet.setPreferredSize(new Dimension(150, 36));
        btnKaydet.addActionListener(e -> kaydet());

        butonPaneli.add(btnKaydet);
        add(butonPaneli, BorderLayout.SOUTH);
    }
    private void alanlariAyarla() {
        if (cmbTur.getSelectedIndex() == 0) {
            txtSarsinti.setEnabled(true);
            txtKapakLimiti.setEnabled(false);
            txtSicaklik.setText("4.0");
        } else {
            txtSarsinti.setEnabled(false);
            txtKapakLimiti.setEnabled(true);
            txtSicaklik.setText("-70.0");
        }
    }

    private void kaydet() {
        // kullanıcının hatalı giriş yapmasına karşı try-catch
        try {
            String kod = txtKod.getText();
            String icerik = txtIcerik.getText();
            double sicaklik = Double.parseDouble(txtSicaklik.getText().trim().replace(",", "."));

            if (cmbTur.getSelectedIndex() == 0) {
                int sarsinti = Integer.parseInt(txtSarsinti.getText().trim());
                yonetici.kapsulEkle(new OrganNakilUnitesi(kod, icerik, sicaklik, sarsinti));
            } else {
                int kapakLimiti = Integer.parseInt(txtKapakLimiti.getText().trim());
                yonetici.kapsulEkle(new UltraSogukAsiKapsulu(kod, icerik, sicaklik, kapakLimiti));
            }

            dispose(); // Hata yoksa pencereyi kapat
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Sıcaklık, sarsıntı veya kapak alanlarına sadece sayı giriniz!", "Format Hatası", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Doğrulama Hatası", JOptionPane.WARNING_MESSAGE);
        }
    }
}