package arayuz;

import bilesenler.ModernButon;
import bilesenler.Tema;
import bilesenler.YuvarlakPanel;
import model.TasiyiciKapsul;
import servis.TelemetriYoneticisi;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;

public class AnaPencere extends JFrame {
    private TelemetriYoneticisi yonetici;
    private JTable tablo;
    private DefaultTableModel tabloModeli;

    private JLabel lblToplamSayi;
    private JLabel lblNormalSayi;
    private JLabel lblAcilSayi;
    private JLabel lblKarantinaSayi;
    private YuvarlakPanel kartAcilRota;

    private JComboBox<String> cmbFiltre;
    private JTextField txtArama;

    private YuvarlakPanel acilAlarmBandi;
    private JLabel lblAcilAlarmMetni;

    // sağ taraftaki canlı detay monitörü
    private YuvarlakPanel detayKarti;
    private JLabel lblDetayKod;
    private JLabel lblDetayIcerik;
    private JLabel lblDetayTur;
    private JLabel lblDetaySicaklik;
    private JLabel lblDetaySure;
    private JLabel lblDetaySensor;
    private JProgressBar barDetayCanlilik;
    private JLabel lblDetayDurumRozeti;
    private JLabel lblDetayNot;

    public AnaPencere() {
        yonetici = new TelemetriYoneticisi();

        setTitle("BioChain - Biyomedikal Soğuk Zincir Telemetri Paneli");
        setSize(1340, 680);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(Tema.ARKA_PLAN);
        setLayout(new BorderLayout(14, 14));

        solKomutaPaneliOlustur();
        ortaMerkezPaneliOlustur();
        sagDetayPaneliOlustur();
        ekraniGuncelle();
    }

    private void solKomutaPaneliOlustur() {
        JPanel solPanel = new JPanel(new BorderLayout(10, 16));
        solPanel.setBackground(Tema.SIDEBAR_ARKA_PLAN);
        solPanel.setPreferredSize(new Dimension(255, 0));
        solPanel.setBorder(new EmptyBorder(20, 16, 20, 16));

        JPanel markaPaneli = new JPanel(new GridLayout(2, 1, 0, 2));
        markaPaneli.setOpaque(false);
        JLabel lblLogo = new JLabel("BioChain v1.0");
        lblLogo.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblLogo.setForeground(Color.WHITE);
        JLabel lblAlt = new JLabel("Soğuk Zincir Komuta Merkezi");
        lblAlt.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblAlt.setForeground(new Color(153, 246, 228));
        markaPaneli.add(lblLogo);
        markaPaneli.add(lblAlt);
        solPanel.add(markaPaneli, BorderLayout.NORTH);

        JPanel miniKartGrid = new JPanel(new GridLayout(2, 2, 10, 10));
        miniKartGrid.setOpaque(false);

        lblToplamSayi = new JLabel("0");
        lblNormalSayi = new JLabel("0");
        lblAcilSayi = new JLabel("0");
        lblKarantinaSayi = new JLabel("0");

        kartAcilRota = miniKartHazirla("Acil Rota", lblAcilSayi, Tema.TURUNCU);

        miniKartGrid.add(miniKartHazirla("Toplam", lblToplamSayi, Tema.ANA_MAVI));
        miniKartGrid.add(miniKartHazirla("Normal", lblNormalSayi, Tema.YESIL));
        miniKartGrid.add(kartAcilRota);
        miniKartGrid.add(miniKartHazirla("Karantina", lblKarantinaSayi, Tema.KIRMIZI));

        JPanel butonListesi = new JPanel(new GridLayout(4, 1, 0, 10));
        butonListesi.setOpaque(false);

        ModernButon btnEkle = new ModernButon("+ Yeni Kapsül Ekle", Tema.ANA_MAVI);
        ModernButon btnIlerlet = new ModernButon("+30 Dk Simüle Et", Tema.YESIL);
        ModernButon btnRiskTesti = new ModernButon("Sarsıntı / Kapak Testi", Tema.TURUNCU);
        ModernButon btnSil = new ModernButon("Seçili Kaydı Sil", Tema.KIRMIZI);

        btnEkle.setPreferredSize(new Dimension(0, 40));
        btnIlerlet.setPreferredSize(new Dimension(0, 40));
        btnRiskTesti.setPreferredSize(new Dimension(0, 40));
        btnSil.setPreferredSize(new Dimension(0, 40));

        btnEkle.addActionListener(e -> {
            KapsulEkleDiyalog diyalog = new KapsulEkleDiyalog(this, yonetici);
            diyalog.setVisible(true);
            ekraniGuncelle();
        });

        btnIlerlet.addActionListener(e -> {
            yonetici.zamaniIlerlet(30);
            ekraniGuncelle();
        });

        btnRiskTesti.addActionListener(e -> {
            int secili = tablo.getSelectedRow();
            if (secili == -1) {
                JOptionPane.showMessageDialog(this, "Lütfen önce tablodan bir kapsül seçin!", "Uyarı", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String seciliKod = tablo.getValueAt(secili, 0).toString();
            yonetici.anomaliTestiUygula(seciliKod);
            ekraniGuncelle();
        });

        btnSil.addActionListener(e -> {
            int secili = tablo.getSelectedRow();
            if (secili == -1) {
                JOptionPane.showMessageDialog(this, "Silmek için tablodan bir satır seçmelisiniz.", "Uyarı", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String seciliKod = tablo.getValueAt(secili, 0).toString();
            yonetici.kapsulSil(seciliKod);
            ekraniGuncelle();
        });

        butonListesi.add(btnEkle);
        butonListesi.add(btnIlerlet);
        butonListesi.add(btnRiskTesti);
        butonListesi.add(btnSil);

        JPanel ortaVeAlt = new JPanel(new BorderLayout(0, 18));
        ortaVeAlt.setOpaque(false);
        ortaVeAlt.add(miniKartGrid, BorderLayout.NORTH);
        ortaVeAlt.add(butonListesi, BorderLayout.SOUTH);

        solPanel.add(ortaVeAlt, BorderLayout.CENTER);
        add(solPanel, BorderLayout.WEST);
    }

    private YuvarlakPanel miniKartHazirla(String baslik, JLabel sayiEtiketi, Color renk) {
        YuvarlakPanel kart = new YuvarlakPanel(14, Tema.KART_ARKA_PLAN);
        kart.setLayout(new BorderLayout(2, 2));
        kart.setBorder(new EmptyBorder(10, 12, 10, 12));

        JLabel lblBaslik = new JLabel(baslik);
        lblBaslik.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblBaslik.setForeground(Color.GRAY);

        sayiEtiketi.setFont(Tema.KART_SAYI_FONT);
        sayiEtiketi.setForeground(renk);

        kart.add(lblBaslik, BorderLayout.NORTH);
        kart.add(sayiEtiketi, BorderLayout.CENTER);
        return kart;
    }

    // acil rota alarmı  telemetri Tablosu
    private void ortaMerkezPaneliOlustur() {
        JPanel merkezPanel = new JPanel(new BorderLayout(0, 10));
        merkezPanel.setOpaque(false);
        merkezPanel.setBorder(new EmptyBorder(16, 0, 16, 0));

        JPanel ustBlok = new JPanel(new BorderLayout(0, 8));
        ustBlok.setOpaque(false);

        // filtre ve aramakartı
        YuvarlakPanel filtreKarti = new YuvarlakPanel(14, Tema.KART_ARKA_PLAN);
        filtreKarti.setLayout(new FlowLayout(FlowLayout.LEFT, 12, 10));

        JLabel lblFiltre = new JLabel("Kapsül Türü:");
        lblFiltre.setFont(Tema.KALIN_FONT);
        lblFiltre.setForeground(Tema.KOYU_METIN);

        cmbFiltre = new JComboBox<>(new String[]{"Tümü", "Sadece Organ Nakil", "Sadece Ultra Soğuk Aşı"});
        cmbFiltre.setFont(Tema.NORMAL_FONT);
        cmbFiltre.setPreferredSize(new Dimension(180, 30));
        cmbFiltre.addActionListener(e -> ekraniGuncelle());

        JLabel lblArama = new JLabel("  Kapsül / İçerik Ara:");
        lblArama.setFont(Tema.KALIN_FONT);
        lblArama.setForeground(Tema.KOYU_METIN);

        txtArama = new JTextField(15);
        txtArama.setFont(Tema.NORMAL_FONT);
        txtArama.setPreferredSize(new Dimension(180, 30));
        txtArama.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                ekraniGuncelle();
            }
        });

        filtreKarti.add(lblFiltre);
        filtreKarti.add(cmbFiltre);
        filtreKarti.add(lblArama);
        filtreKarti.add(txtArama);
        ustBlok.add(filtreKarti, BorderLayout.NORTH);

        // %25 acil rota olduğunda ortaya çıkan uyarı
        acilAlarmBandi = new YuvarlakPanel(12, new Color(217, 119, 6));
        acilAlarmBandi.setLayout(new BorderLayout());
        acilAlarmBandi.setBorder(new EmptyBorder(9, 14, 9, 14));
        acilAlarmBandi.setVisible(false);

        lblAcilAlarmMetni = new JLabel("ACİL ROTA ALARMI");
        lblAcilAlarmMetni.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblAcilAlarmMetni.setForeground(Color.WHITE);
        acilAlarmBandi.add(lblAcilAlarmMetni, BorderLayout.CENTER);
        ustBlok.add(acilAlarmBandi, BorderLayout.SOUTH);

        merkezPanel.add(ustBlok, BorderLayout.NORTH);

        // Telemetri Tablosu
        String[] kolonlar = {"Kod", "Tür", "Taşınan İçerik", "Sıcaklık", "Kalan Süre", "Canlılık", "Sensör", "Durum"};
        tabloModeli = new DefaultTableModel(kolonlar, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablo = new JTable(tabloModeli);
        tablo.setRowHeight(35);
        tablo.setFont(Tema.NORMAL_FONT);
        tablo.getTableHeader().setFont(Tema.KALIN_FONT);
        tablo.getTableHeader().setBackground(Tema.ANA_MAVI);
        tablo.getTableHeader().setForeground(Color.WHITE);
        tablo.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        tablo.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                detayPaneliniGuncelle();
            }
        });

        // Satır ve Durum Rozeti Renklendirme
        tablo.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel c = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                String durum = table.getValueAt(row, 7).toString();
                c.setHorizontalAlignment(column == 7 ? SwingConstants.CENTER : SwingConstants.LEFT);

                if (column == 7) {
                    c.setFont(new Font("Segoe UI", Font.BOLD, 12));
                    if ("KARANTINA".equals(durum)) {
                        c.setBackground(Tema.KIRMIZI);
                        c.setForeground(Color.WHITE);
                    } else if ("ACIL_ROTA".equals(durum)) {
                        c.setBackground(new Color(234, 88, 12));
                        c.setForeground(Color.WHITE);
                    } else {
                        c.setBackground(new Color(220, 252, 231));
                        c.setForeground(new Color(21, 128, 61));
                    }
                    return c;
                }

                if (!isSelected) {
                    if ("KARANTINA".equals(durum)) {
                        c.setBackground(new Color(254, 226, 226));
                        c.setForeground(Tema.KOYU_METIN);
                        c.setFont(Tema.NORMAL_FONT);
                    } else if ("ACIL_ROTA".equals(durum)) {
                        c.setBackground(new Color(253, 230, 138));
                        c.setForeground(new Color(120, 53, 15));
                        c.setFont(Tema.KALIN_FONT);
                    } else {
                        c.setBackground(Color.WHITE);
                        c.setForeground(Tema.KOYU_METIN);
                        c.setFont(Tema.NORMAL_FONT);
                    }
                }
                return c;
            }
        });

        // 5. Sütun (Canlılık) için görsel JProgressBar çizimi
        tablo.getColumnModel().getColumn(5).setCellRenderer((table, value, isSelected, hasFocus, row, column) -> {
            int yuzde = Integer.parseInt(value.toString().replace("%", ""));
            JProgressBar bar = new JProgressBar(0, 100);
            bar.setValue(yuzde);
            bar.setStringPainted(true);
            bar.setString("%" + yuzde);
            bar.setFont(new Font("Segoe UI", Font.BOLD, 11));

            if (yuzde <= 25) {
                bar.setForeground(new Color(234, 88, 12));
            } else if (yuzde <= 50) {
                bar.setForeground(Tema.TURUNCU);
            } else {
                bar.setForeground(Tema.YESIL);
            }
            return bar;
        });

        JScrollPane scrollPane = new JScrollPane(tablo);
        scrollPane.getViewport().setBackground(Color.WHITE);
        merkezPanel.add(scrollPane, BorderLayout.CENTER);

        add(merkezPanel, BorderLayout.CENTER);
    }

    // 3. SAĞ BÖLGE: Koyu Başlıklı ve Kutucuklu Canlı Kapsül Monitörü
    private void sagDetayPaneliOlustur() {
        JPanel sagKapsayici = new JPanel(new BorderLayout());
        sagKapsayici.setOpaque(false);
        sagKapsayici.setPreferredSize(new Dimension(275, 0));
        sagKapsayici.setBorder(new EmptyBorder(16, 0, 16, 16));

        detayKarti = new YuvarlakPanel(16, new Color(240, 253, 250));
        detayKarti.setLayout(new BorderLayout(0, 10));
        detayKarti.setBorder(new EmptyBorder(14, 14, 14, 14));

        // Koyu Teal Üst Başlık Bandı
        YuvarlakPanel ustBaslikKutusu = new YuvarlakPanel(12, Tema.SIDEBAR_ARKA_PLAN);
        ustBaslikKutusu.setLayout(new GridLayout(3, 1, 0, 2));
        ustBaslikKutusu.setBorder(new EmptyBorder(10, 12, 10, 12));

        JLabel lblMonBaslik = new JLabel("CANLI KAPSÜL MONİTÖRÜ");
        lblMonBaslik.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblMonBaslik.setForeground(new Color(153, 246, 228));

        lblDetayKod = new JLabel("Seçim Bekleniyor");
        lblDetayKod.setFont(new Font("Segoe UI", Font.BOLD, 19));
        lblDetayKod.setForeground(Color.WHITE);

        lblDetayIcerik = new JLabel("Tablodan kapsül seçiniz");
        lblDetayIcerik.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblDetayIcerik.setForeground(new Color(204, 251, 241));

        ustBaslikKutusu.add(lblMonBaslik);
        ustBaslikKutusu.add(lblDetayKod);
        ustBaslikKutusu.add(lblDetayIcerik);
        detayKarti.add(ustBaslikKutusu, BorderLayout.NORTH);

        // Orta Telemetri Kutucukları
        JPanel veriKutulari = new JPanel(new GridLayout(5, 1, 0, 8));
        veriKutulari.setOpaque(false);

        lblDetayTur = new JLabel("-");
        lblDetaySicaklik = new JLabel("-");
        lblDetaySure = new JLabel("-");
        lblDetaySensor = new JLabel("-");

        veriKutulari.add(veriSatiriKutusu("Kapsül Türü", lblDetayTur, Tema.KOYU_METIN));
        veriKutulari.add(veriSatiriKutusu("İç Sıcaklık", lblDetaySicaklik, Tema.ANA_MAVI));
        veriKutulari.add(veriSatiriKutusu("Kalan Süre", lblDetaySure, Tema.KOYU_METIN));
        veriKutulari.add(veriSatiriKutusu("Sensör Durumu", lblDetaySensor, Tema.KOYU_METIN));

        // Canlılık Barı Kutusu
        JPanel barKutusu = new JPanel(new BorderLayout(0, 4));
        barKutusu.setBackground(Color.WHITE);
        barKutusu.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(203, 213, 225), 1, true),
                new EmptyBorder(6, 10, 6, 10)
        ));
        JLabel lblBarBaslik = new JLabel("Biyolojik Canlılık Oranı");
        lblBarBaslik.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblBarBaslik.setForeground(Color.GRAY);

        barDetayCanlilik = new JProgressBar(0, 100);
        barDetayCanlilik.setStringPainted(true);
        barDetayCanlilik.setFont(new Font("Segoe UI", Font.BOLD, 11));

        barKutusu.add(lblBarBaslik, BorderLayout.NORTH);
        barKutusu.add(barDetayCanlilik, BorderLayout.CENTER);
        veriKutulari.add(barKutusu);

        detayKarti.add(veriKutulari, BorderLayout.CENTER);

        // Alt Durum Rozeti ve Aksiyon Notu
        JPanel altDurumPaneli = new JPanel(new BorderLayout(0, 6));
        altDurumPaneli.setOpaque(false);

        lblDetayDurumRozeti = new JLabel("BEKLEMEDE", SwingConstants.CENTER);
        lblDetayDurumRozeti.setOpaque(true);
        lblDetayDurumRozeti.setBackground(new Color(203, 213, 225));
        lblDetayDurumRozeti.setForeground(Tema.KOYU_METIN);
        lblDetayDurumRozeti.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblDetayDurumRozeti.setBorder(new EmptyBorder(7, 8, 7, 8));

        lblDetayNot = new JLabel("<html><i>İncelemek için tablodan bir satıra tıklayın.</i></html>");
        lblDetayNot.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblDetayNot.setForeground(Tema.KOYU_METIN);

        altDurumPaneli.add(lblDetayDurumRozeti, BorderLayout.NORTH);
        altDurumPaneli.add(lblDetayNot, BorderLayout.CENTER);
        detayKarti.add(altDurumPaneli, BorderLayout.SOUTH);

        sagKapsayici.add(detayKarti, BorderLayout.CENTER);
        add(sagKapsayici, BorderLayout.EAST);
    }

    private JPanel veriSatiriKutusu(String etiket, JLabel degerEtiketi, Color degerRengi) {
        JPanel kutu = new JPanel(new BorderLayout());
        kutu.setBackground(Color.WHITE);
        kutu.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(203, 213, 225), 1, true),
                new EmptyBorder(6, 10, 6, 10)
        ));

        JLabel lblSol = new JLabel(etiket);
        lblSol.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSol.setForeground(Color.GRAY);

        degerEtiketi.setFont(new Font("Segoe UI", Font.BOLD, 13));
        degerEtiketi.setForeground(degerRengi);

        kutu.add(lblSol, BorderLayout.WEST);
        kutu.add(degerEtiketi, BorderLayout.EAST);
        return kutu;
    }

    private void detayPaneliniGuncelle() {
        int secili = tablo.getSelectedRow();
        if (secili < 0 || secili >= tablo.getRowCount()) {
            detayKarti.setBackground(new Color(240, 253, 250));
            lblDetayKod.setText("Seçim Bekleniyor");
            lblDetayIcerik.setText("Tablodan kapsül seçiniz");
            lblDetayTur.setText("-");
            lblDetaySicaklik.setText("-");
            lblDetaySure.setText("-");
            lblDetaySensor.setText("-");
            barDetayCanlilik.setValue(0);
            barDetayCanlilik.setString("%0");
            lblDetayDurumRozeti.setText("BEKLEMEDE");
            lblDetayDurumRozeti.setBackground(new Color(203, 213, 225));
            lblDetayDurumRozeti.setForeground(Tema.KOYU_METIN);
            lblDetayNot.setText("<html><i>İncelemek için tablodan bir satıra tıklayın.</i></html>");
            detayKarti.repaint();
            return;
        }

        lblDetayKod.setText(tablo.getValueAt(secili, 0).toString());
        lblDetayTur.setText(tablo.getValueAt(secili, 1).toString());
        lblDetayIcerik.setText(tablo.getValueAt(secili, 2).toString());
        lblDetaySicaklik.setText(tablo.getValueAt(secili, 3).toString());
        lblDetaySure.setText(tablo.getValueAt(secili, 4).toString());
        lblDetaySensor.setText(tablo.getValueAt(secili, 6).toString());

        int yuzde = Integer.parseInt(tablo.getValueAt(secili, 5).toString().replace("%", ""));
        barDetayCanlilik.setValue(yuzde);
        barDetayCanlilik.setString("%" + yuzde);

        String durum = tablo.getValueAt(secili, 7).toString();
        if ("KARANTINA".equals(durum)) {
            detayKarti.setBackground(new Color(254, 226, 226));
            barDetayCanlilik.setForeground(Tema.KIRMIZI);
            lblDetayDurumRozeti.setText("KARANTİNA - İPTAL");
            lblDetayDurumRozeti.setBackground(Tema.KIRMIZI);
            lblDetayDurumRozeti.setForeground(Color.WHITE);
            lblDetayNot.setText("<html><b>KRİTİK İHLAL:</b> Sıcaklık veya süre sınırı aşıldı. Kullanımı kilitlendi!</html>");
        } else if ("ACIL_ROTA".equals(durum)) {
            detayKarti.setBackground(new Color(254, 243, 199));
            barDetayCanlilik.setForeground(new Color(234, 88, 12));
            lblDetayDurumRozeti.setText("ACİL ROTA (<%25)");
            lblDetayDurumRozeti.setBackground(new Color(234, 88, 12));
            lblDetayDurumRozeti.setForeground(Color.WHITE);
            lblDetayNot.setText("<html><b>ACİL YÖNLENDİRME:</b> Canlılık %25 altında! En yakın yedek soğutma merkezine sevk edin.</html>");
        } else {
            detayKarti.setBackground(new Color(240, 253, 250));
            barDetayCanlilik.setForeground(Tema.YESIL);
            lblDetayDurumRozeti.setText("NORMAL SEYİR");
            lblDetayDurumRozeti.setBackground(Tema.YESIL);
            lblDetayDurumRozeti.setForeground(Color.WHITE);
            lblDetayNot.setText("<html>Soğuk zincir parametreleri güvenli aralıkta seyrediyor.</html>");
        }
        detayKarti.repaint();
    }

    public void ekraniGuncelle() {
        String oncekiSeciliKod = null;
        int seciliSatir = tablo.getSelectedRow();
        if (seciliSatir >= 0 && seciliSatir < tablo.getRowCount()) {
            oncekiSeciliKod = tablo.getValueAt(seciliSatir, 0).toString();
        }

        tabloModeli.setRowCount(0);

        String seciliFiltre = cmbFiltre.getSelectedItem().toString();
        String aramaKelimesi = txtArama.getText();
        ArrayList<TasiyiciKapsul> gosterilecekListe = yonetici.filtreliListeyiGetir(seciliFiltre, aramaKelimesi);

        int yenidenSecilecekIndex = -1;
        for (int i = 0; i < gosterilecekListe.size(); i++) {
            TasiyiciKapsul k = gosterilecekListe.get(i);
            Object[] satir = {
                    k.getKapsulKodu(),
                    k.getTurAdi(),
                    k.getIcerikAdi(),
                    String.format("%.1f °C", k.getSicaklik()),
                    k.getKalanSureDk() + " dk",
                    "%" + k.getCanlilikYuzdesi(),
                    k.getOzelBilgi(),
                    k.getDurum()
            };
            tabloModeli.addRow(satir);

            if (oncekiSeciliKod != null && oncekiSeciliKod.equals(k.getKapsulKodu())) {
                yenidenSecilecekIndex = i;
            }
        }

        int acilSayisi = yonetici.durumSayisiGetir("ACIL_ROTA");

        lblToplamSayi.setText("" + yonetici.getKapsulListesi().size());
        lblNormalSayi.setText("" + yonetici.durumSayisiGetir("NORMAL"));
        lblAcilSayi.setText("" + acilSayisi);
        lblKarantinaSayi.setText("" + yonetici.durumSayisiGetir("KARANTINA"));

        // Acil rota varsa sol mini kartı ve tablo üstü alarm bandını öne çıkar
        if (acilSayisi > 0) {
            kartAcilRota.setBackground(new Color(254, 243, 199));
            acilAlarmBandi.setVisible(true);
            lblAcilAlarmMetni.setText("ACİL ROTA ALARMI: " + acilSayisi + " kapsül kritik canlılık (%25) sınırının altında! En yakın yedek merkeze yönlendirin.");
        } else {
            kartAcilRota.setBackground(Tema.KART_ARKA_PLAN);
            acilAlarmBandi.setVisible(false);
        }
        kartAcilRota.repaint();

        if (yenidenSecilecekIndex != -1) {
            tablo.setRowSelectionInterval(yenidenSecilecekIndex, yenidenSecilecekIndex);
        } else if (tablo.getRowCount() > 0) {
            tablo.setRowSelectionInterval(0, 0);
        }
        detayPaneliniGuncelle();
    }
}