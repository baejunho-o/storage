package SwingProject;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.util.*;
import java.util.List;

public class MainFrame extends JFrame {
    Container frame = getContentPane();
    JComboBox<String> FileList;

    File folder = new File("res");
    File[] files = folder.listFiles();

    JPanel NorthPanel, CenterPanel, LoginPanel;

    JComboBox<String> FileSelect;
    JTextField Searching;
    JButton AscBtn, DecsBtn, MenuBtn, SearchBtn, quizBtn, quizBtn2, LoginBtn, addVocBtn, deleteVocBtn, editVocBtn, PrintIncorrectsBtn, FlashCardBtn, StatisticBtn;
    JTable table;
    DefaultTableModel model;
    String[] header = {"영단어", "뜻"};

    VocManager manager = new VocManager("홍길동");

    private String selectedFilename;

    boolean flag = true;
    boolean login = false;

    public MainFrame() {
        this.setTitle("9조 Swing 구현");
        this.setSize(1000, 700);
        this.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        this.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                SaveAll();
                System.exit(0);
            }
        });
        this.setLocationRelativeTo(null);
        initLayout();
        this.setVisible(true);
    }

    private void initLayout() {
        if (!login) {
            initLogin();
        } else {
            initMenu();
            initNorthPanel();
            initCenterPanel();
            initVocManager(selectedFilename);
            initTableData();
        }

    }

    private void initLogin() {
        this.LoginPanel = new JPanel();
        FileSelect = new JComboBox<>(Arrays.stream(files).map(File::getName).toArray(String[]::new));
        LoginBtn = new JButton("선택");
        LoginBtn.addActionListener(e -> {
            selectedFilename = (String) FileSelect.getSelectedItem();
            login = true;

            frame.removeAll();
            frame.revalidate();
            frame.repaint();
            initLayout();
        });

        LoginPanel.add(FileSelect);
        LoginPanel.add(LoginBtn);
        frame.add(LoginPanel,"Center");
    }

    private void initMenu() {
        JMenuBar menuBar = new JMenuBar();
        JMenu FileOption = new JMenu("File");

        JMenuItem FileSave = new JMenuItem("파일 저장");
        FileSave.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            chooser.setCurrentDirectory(new File("res"));
            chooser.setAcceptAllFileFilterUsed(false);
            FileNameExtensionFilter filter = new FileNameExtensionFilter("텍스트 파일", "txt");
            chooser.setFileFilter(filter);
            int ret = chooser.showSaveDialog(null);
            if (ret == JFileChooser.APPROVE_OPTION) {
                String pathName = chooser.getSelectedFile().getPath();
                if (!pathName.toLowerCase().endsWith(".txt")) {
                    pathName = pathName + ".txt";
                }
                boolean save = manager.WordSave(pathName);
                if (save) {
                    refreshComboBox();
                    JOptionPane.showMessageDialog(this, "저장 성공", "저장 성공", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this, "저장 실패", "저장 실패", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        JMenuItem FileLoad = new JMenuItem("파일 불러오기");
        FileLoad.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            chooser.setAcceptAllFileFilterUsed(false);
            FileNameExtensionFilter filter = new FileNameExtensionFilter("텍스트 파일", "txt");
            chooser.setFileFilter(filter);
            int ret = chooser.showOpenDialog(null);
            if (ret == JFileChooser.APPROVE_OPTION) {
                String pathAndfilename = chooser.getSelectedFile().getPath();
                String filename = chooser.getSelectedFile().getName();
                System.out.println(pathAndfilename);
                manager.WordLoad(filename, pathAndfilename);
                refreshComboBox();
                initTableData();
            }
        });

        JMenuItem IncorrectsSave = new JMenuItem("오답노트 저장");
        IncorrectsSave.addActionListener(e -> {
            SaveIncorrects();
        });

        FileOption.add(FileSave);
        FileOption.add(FileLoad);
        FileOption.add(IncorrectsSave);

        menuBar.add(FileOption);

        this.setJMenuBar(menuBar);
    }

    private void initCenterPanel() {
        this.model = new DefaultTableModel(header, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        this.table = new JTable(model);
        frame.add(new JScrollPane(table), "Center");
    }

    private void initNorthPanel() {
        this.NorthPanel = new JPanel();

        Searching = new JTextField(15);
        Searching.addActionListener(e -> {
            List<Word> list = manager.searchVoc(Searching.getText());
            if (!list.isEmpty()) {
                removeTableData();
                for (Word w : list) {
                    model.addRow(new String[]{w.eng, w.kor});
                }
            } else {
                JOptionPane.showMessageDialog(this, "단어를 찾을 수 없습니다.");
                return;
            }
            Searching.setText("");
        });
        SearchBtn = new JButton("검색");
        SearchBtn.addActionListener(e -> {
            List<Word> list = manager.searchVoc(Searching.getText());
            if (!list.isEmpty()) {
                removeTableData();
                for (Word w : list) {
                    model.addRow(new String[]{w.eng, w.kor});
                }
            } else {
                JOptionPane.showMessageDialog(this, "단어를 찾을 수 없습니다.");
                return;
            }
            Searching.setText("");
        });

        FileSelect = new JComboBox<>(Arrays.stream(files).map(File::getName).toArray(String[]::new));
        FileSelect.setPreferredSize(new Dimension(100, 25));
        FileSelect.addActionListener(e -> {
            initVocManager();
        });

        MenuBtn = new JButton("메뉴 선택");
        MenuBtn.addActionListener(e -> {
            JDialog FunctionMenu = new JDialog((Frame) null, "기능 선택", true);
            FunctionMenu.setSize(1000, 100);
            FunctionMenu.setLayout(new GridLayout());
            FunctionMenu.setLocationRelativeTo(null);

            this.quizBtn = new JButton("주관식 퀴즈");
            this.quizBtn.addActionListener(E -> startSubjectQuiz());

            this.quizBtn2 = new JButton("객관식 퀴즈");
            this.quizBtn2.addActionListener(E -> startObjectQuiz());

            this.addVocBtn = new JButton("단어 추가");
            this.addVocBtn.addActionListener(E -> {
                try {
                    String eng = JOptionPane.showInputDialog(this, "추가 할 영단어를 입력해주세요.", "단어 추가", JOptionPane.QUESTION_MESSAGE);
                    for (int i = 0; i < eng.length(); i++) {
                        char temp = eng.charAt(i);
                        int ascii = (int) temp;
                        if (65 > ascii || (ascii > 90 && ascii < 97) || 122 < ascii) {
                            if (ascii == 32) continue;
                            else throw new Exception("Not English");
                        }
                    }

                    String kor = JOptionPane.showInputDialog(this, "영단어의 한국어 뜻을 입력해주세요.", "단어 추가", JOptionPane.QUESTION_MESSAGE);
                    boolean success = manager.addWord(new Word(eng, kor));
                    if (success) {
                        JOptionPane.showMessageDialog(this, "단어 추가 성공", "단어 추가", JOptionPane.INFORMATION_MESSAGE);
                    } else {
                        JOptionPane.showMessageDialog(this, "단어 추가 실패", "단어 추가", JOptionPane.ERROR_MESSAGE);
                    }
                    initTableData();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this,"영단어가 아닙니다.","오류",JOptionPane.ERROR_MESSAGE);
                }
            });

            this.deleteVocBtn = new JButton("단어 삭제");
            deleteVocBtn.addActionListener(E -> {
                String wordToDelete = JOptionPane.showInputDialog(this, "삭제할 영단어를 입력하세요", "단어 삭제", JOptionPane.QUESTION_MESSAGE);

                if (wordToDelete == null || wordToDelete.trim().isEmpty()) {
                    return;
                }
                wordToDelete = wordToDelete.trim();

                try {
                    for (int i = 0; i < wordToDelete.length(); i++) {
                        char temp = wordToDelete.charAt(i);
                        int ascii = (int) temp;
                        if (65 > ascii || (ascii > 90 && ascii < 97) || 122 < ascii) {
                            if (ascii == 32) continue;
                            else throw new Exception("Not English");
                        }
                    }

                    Iterator<Word> words = manager.voc.iterator();
                    boolean removed = false;
                    while (words.hasNext()) {
                        Word w = words.next();
                        if (w.eng.equals(wordToDelete)) {
                            words.remove();
                            removed = true;
                            break;
                        }
                    }

                    if (removed) {
                        JOptionPane.showMessageDialog(this, wordToDelete + "이(가) 삭제되었습니다.", "삭제 성공", JOptionPane.INFORMATION_MESSAGE);
                        initTableData();
                    } else {
                        JOptionPane.showMessageDialog(this, "해당 단어가 단어장에 없습니다.", "삭제 실패", JOptionPane.WARNING_MESSAGE);
                    }

                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "삭제 실패 : 영단어가 아닙니다.", "오류", JOptionPane.ERROR_MESSAGE);
                }
            });

            this.editVocBtn = new JButton("단어 수정");
            editVocBtn.addActionListener(E -> {
                String targetWord = JOptionPane.showInputDialog(this, "수정할 영단어를 입력해주세요.", "단어 수정", JOptionPane.QUESTION_MESSAGE);
                if (targetWord == null || targetWord.trim().isEmpty()) return;
                targetWord = targetWord.trim();

                int index = -1;
                Word foundWord = null;

                for (int i = 0; i < manager.voc.size(); i++) {
                    if (manager.voc.get(i).eng.equals(targetWord)) {
                        index = i;
                        foundWord = manager.voc.get(i);
                        break;
                    }
                }

                if (index == -1) {
                    JOptionPane.showMessageDialog(this, "해당 단어가 단어장에 없습니다.", "찾을 수 없음", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                String[] options = {"영단어 수정", "한국어 뜻 수정"};
                int choice = JOptionPane.showOptionDialog(this,
                        "수정하려는 단어: " + foundWord.eng + " (" + foundWord.kor + ")\n어떤 항목을 수정하시겠습니까?",
                        "수정 메뉴 선택",
                        JOptionPane.DEFAULT_OPTION,
                        JOptionPane.QUESTION_MESSAGE,
                        null,
                        options,
                        options[0]);

                if (choice == JOptionPane.CLOSED_OPTION) return;

                try {
                    String newEng = foundWord.eng;
                    String newKor = foundWord.kor;

                    if (choice == 0) {
                        String input = JOptionPane.showInputDialog(this, "새로운 영단어를 입력하세요:", "영단어 수정", JOptionPane.QUESTION_MESSAGE);
                        if (input == null) return;
                        input = input.trim();

                        for (int i = 0; i < input.length(); i++) {
                            char temp = input.charAt(i);
                            int ascii = (int) temp;
                            if (65 > ascii || (ascii > 90 && ascii < 97) || 122 < ascii) {
                                if (ascii == 32) continue;
                                else throw new Exception("Not English");
                            }
                        }
                        newEng = input;

                    } else if (choice == 1) {
                        String input = JOptionPane.showInputDialog(this, "새로운 한국어 뜻을 입력하세요:", "뜻 수정", JOptionPane.QUESTION_MESSAGE);
                        if (input == null) return;
                        input = input.trim();

                        for (char temp : input.toCharArray()) {
                            if (!(temp >= '가' && temp <= '힣')) {
                                if (temp != 32) throw new Exception("Not Korean");
                            }
                        }
                        newKor = input;
                    }

                    manager.voc.set(index, new Word(newEng, newKor));
                    JOptionPane.showMessageDialog(this, "수정이 완료 되었습니다", "성공", JOptionPane.INFORMATION_MESSAGE);
                    initTableData();

                } catch (Exception ex) {
                    String msg = ex.getMessage();
                    if ("Not English".equals(msg)) {
                        JOptionPane.showMessageDialog(this, "수정 실패 : 영어가 아닙니다.", "입력 오류", JOptionPane.ERROR_MESSAGE);
                    } else if ("Not Korean".equals(msg)) {
                        JOptionPane.showMessageDialog(this, "수정 실패 : 한국어가 아닙니다.", "입력 오류", JOptionPane.ERROR_MESSAGE);
                    } else {
                        JOptionPane.showMessageDialog(this, "오류가 발생했습니다.", "오류", JOptionPane.ERROR_MESSAGE);
                    }
                }
            });

            this.PrintIncorrectsBtn = new JButton("오답노트 보기");
            this.PrintIncorrectsBtn.addActionListener(E -> {
                PrintIncorrects();
            });

            this.FlashCardBtn = new JButton("플래시카드 암기");
            this.FlashCardBtn.addActionListener(E -> {
                JDialog FlashCard = new JDialog((JFrame) null, "플래시카드 암기", true);
                FlashCard.setSize(150, 200);
                FlashCard.setLayout(new BorderLayout());
                FlashCard.setLocationRelativeTo(null);

                Iterator<Word> it = manager.voc.iterator();

                final boolean[] showingMeaning = {false};

                JLabel engLabel = new JLabel("", SwingConstants.CENTER);
                JLabel korLabel = new JLabel("", SwingConstants.CENTER);

                final Word[] current = {it.next()};
                engLabel.setText(current[0].eng);

                FlashCard.add(engLabel, BorderLayout.NORTH);
                FlashCard.add(korLabel, BorderLayout.CENTER);

                JButton btn = new JButton("뜻 보기");

                btn.addActionListener(a -> {
                    if (!showingMeaning[0]) {
                        korLabel.setText(current[0].kor);
                        btn.setText("다음 단어");
                        showingMeaning[0] = true;

                    } else {
                        if (it.hasNext()) {
                            current[0] = it.next();
                            engLabel.setText(current[0].eng);
                            korLabel.setText("");
                            btn.setText("뜻 보기");
                            showingMeaning[0] = false;
                        } else {
                            JOptionPane.showMessageDialog(FlashCard, "모든 단어를 완료했습니다!");
                            FlashCard.dispose();
                        }
                    }

                    FlashCard.revalidate();
                    FlashCard.repaint();
                });

                FlashCard.add(btn, BorderLayout.SOUTH);

                FlashCard.setVisible(true);

            });

            StatisticBtn = new JButton("통계 보기");
            StatisticBtn.addActionListener(E -> {
                Statistic();
            });

            FunctionMenu.add(PrintIncorrectsBtn);
            FunctionMenu.add(addVocBtn);
            FunctionMenu.add(deleteVocBtn);
            FunctionMenu.add(editVocBtn);
            FunctionMenu.add(FlashCardBtn);
            FunctionMenu.add(quizBtn);
            FunctionMenu.add(quizBtn2);
            FunctionMenu.add(StatisticBtn);

            FunctionMenu.setVisible(true);

        });

        AscBtn = new JButton("오름차순");
        AscBtn.addActionListener(e -> {
            flag = true;
            initTableData();
        });

        DecsBtn = new JButton("내림차순");
        DecsBtn.addActionListener(e -> {
            flag = false;
            initTableData();
        });


        this.NorthPanel.add(new JLabel("검색할 단어"));
        this.NorthPanel.add(Searching);
        this.NorthPanel.add(SearchBtn);
        this.NorthPanel.add(AscBtn);
        this.NorthPanel.add(DecsBtn);
        this.NorthPanel.add(FileSelect);
        this.NorthPanel.add(MenuBtn);

        this.frame.add(NorthPanel, "North");
    }

    private void refreshComboBox() {
        folder = new File("res");
        files = folder.listFiles();

        String[] names = Arrays.stream(files)
                .map(File::getName)
                .toArray(String[]::new);

        FileSelect.setModel(new DefaultComboBoxModel<>(names));
    }

    private void initVocManager() {
        if (!manager.voc.isEmpty()) {
            manager.voc.clear();
        }
        String filename = (String) FileSelect.getSelectedItem();
        String str = this.manager.makeVoc("res/" + filename);
        JOptionPane.showMessageDialog(this, str);
        initTableData();
    }

    private void initVocManager(String filename) {
        if (!manager.voc.isEmpty()) {
            manager.voc.clear();
        }
        String str = this.manager.makeVoc("res/" + filename);
        JOptionPane.showMessageDialog(this, str);
    }

    private void initTableData() {
        removeTableData();
        if (flag) {
            manager.voc.sort((o1, o2) -> {
                return o1.eng.compareTo(o2.eng);
            });
        } else {
            manager.voc.sort((o1, o2) -> {
                return (o1.eng.compareTo(o2.eng)) * -1;
            });
        }
        for (Word w : manager.voc) {
            model.addRow(new String[]{w.eng, w.kor});
        }
    }

    private void removeTableData() {
        if (model.getRowCount() > 0) {
            model = new DefaultTableModel(header, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };
            table.setModel(model);
        }
    }

    private void startSubjectQuiz() {
        int numQuestions = 10;
        int correct = 0;
        Random rnd = new Random();
        Set<Integer> usedIndex = new HashSet<>();

        JOptionPane.showMessageDialog(
                this,
                "총 " + numQuestions + "문제가 출제됩니다!",
                "퀴즈 시작",
                JOptionPane.INFORMATION_MESSAGE
        );

        for (int q = 1; q <= numQuestions; q++) {
            int idx;
            while (true) {
                idx = rnd.nextInt(manager.voc.size());
                if (usedIndex.add(idx)) break;
            }
            Word word = manager.voc.get(idx);

            String message = "주관식 퀴즈 " + q + " / " + numQuestions + "\n" +
                    "'" + word.kor + "' 의 영단어를 입력하세요.\n\n" +
                    "[힌트]를 보시려면 'hint'를 입력해주세요";

            while (true) {
                String answer = JOptionPane.showInputDialog(this,
                        message, "주관식 문제", JOptionPane.QUESTION_MESSAGE);

                if (answer == null) {
                    int result = JOptionPane.showConfirmDialog(
                            this,
                            "퀴즈를 중단하시겠습니까?",
                            "퀴즈 종료",
                            JOptionPane.YES_NO_OPTION
                    );
                    if (result == JOptionPane.YES_OPTION) {
                        JOptionPane.showMessageDialog(
                                this,
                                "퀴즈를 종료합니다",
                                "결과",
                                JOptionPane.INFORMATION_MESSAGE
                        );
                        return;
                    } else {
                        continue;
                    }
                }
                answer = answer.trim();

                if (answer.equalsIgnoreCase("hint")) {
                    JOptionPane.showMessageDialog(
                            this,
                            "첫 글자 힌트: " + word.eng.charAt(0),
                            "힌트",
                            JOptionPane.INFORMATION_MESSAGE
                    );
                    continue;
                }

                if (answer.equalsIgnoreCase(word.eng)) {
                    JOptionPane.showMessageDialog(
                            this,
                            "정답입니다!",
                            "정답",
                            JOptionPane.INFORMATION_MESSAGE
                    );
                    correct++;
                } else {
                    JOptionPane.showMessageDialog(
                            this,
                            "오답입니다.\n정답: " + word.eng,
                            "오답",
                            JOptionPane.ERROR_MESSAGE
                    );
                    manager.addIncorrects(word);
                }
                break;
            }
        }

        JOptionPane.showMessageDialog(
                this,
                "퀴즈 종료!\n총 " + numQuestions + "문제 중 " + correct + "개 정답입니다!",
                "결과",
                JOptionPane.INFORMATION_MESSAGE
        );
        manager.CorrectRate.add((double)correct/numQuestions);
    }

    private void startObjectQuiz() {
        int numQuestions = 10;
        int correct = 0;
        Random rnd = new Random();
        Set<Integer> used = new HashSet<>();

        for (int q = 1; q <= numQuestions; q++) {

            int idx;
            while (true) {
                idx = rnd.nextInt(manager.voc.size());
                if (used.add(idx)) break;
            }
            Word answerWord = manager.voc.get(idx);

            String[] options = new String[4];
            int correctIndex = rnd.nextInt(4);
            options[correctIndex] = answerWord.kor;

            Set<String> usedKor = new HashSet<>();
            usedKor.add(answerWord.kor);

            for (int i = 0; i < 4; i++) {
                if (i == correctIndex) continue;

                while (true) {
                    int wrongIdx = rnd.nextInt(manager.voc.size());
                    String wrongKor = manager.voc.get(wrongIdx).kor;
                    if (usedKor.add(wrongKor)) {
                        options[i] = wrongKor;
                        break;
                    }
                }
            }

            JRadioButton[] radios = new JRadioButton[4];
            ButtonGroup group = new ButtonGroup();
            JPanel panel = new JPanel();
            panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

            JLabel label = new JLabel(
                    "객관식 퀴즈 " + q + " / " + numQuestions + "\n"
                            + "'" + answerWord.eng + "' 의 뜻을 고르시오\n"
            );
            panel.add(label);

            for (int i = 0; i < 4; i++) {
                radios[i] = new JRadioButton((i + 1) + ") " + options[i]);
                group.add(radios[i]);
                panel.add(radios[i]);
            }

            int result = JOptionPane.showConfirmDialog(
                    this,
                    panel,
                    "객관식 퀴즈",
                    JOptionPane.OK_CANCEL_OPTION
            );

            if (result != JOptionPane.OK_OPTION) {
                JOptionPane.showMessageDialog(this, "퀴즈 종료");
                return;
            }

            // 선택된 값 확인
            int selected = -1;
            for (int i = 0; i < 4; i++) {
                if (radios[i].isSelected()) {
                    selected = i;
                    break;
                }
            }

            if (selected == correctIndex) {
                JOptionPane.showMessageDialog(this, "정답!");
                correct++;
            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "오답!\n정답: " + options[correctIndex]
                );
                manager.addIncorrects(answerWord);
            }
        }

        JOptionPane.showMessageDialog(
                this,
                "총 " + numQuestions + "문제 중 " + correct + "개 정답!"
        );
        manager.CorrectRate.add((double)correct/numQuestions);
    }


    private void PrintIncorrects() {
        removeTableData();
        for (Word w : manager.incorrects) {
            model.addRow(new String[]{w.eng, w.kor});
        }
    }

    private void SaveIncorrects() {
        if (manager.incorrects.isEmpty()) {
            JOptionPane.showMessageDialog(this, "오답노트가 비어있습니다.", "오답노트 저장", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String filename = JOptionPane.showInputDialog(this, "오답노트 이름을 입력해주세요.", "오답노트 저장", JOptionPane.QUESTION_MESSAGE);
        boolean success = manager.SaveIncorrects(filename);
        if (success) {
            refreshComboBox();
            JOptionPane.showMessageDialog(this, "오답노트 저장 성공", "오답노트 저장", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "오답노트 저장 실패", "오답노트 저장", JOptionPane.INFORMATION_MESSAGE);
        }

    }

    private void SaveAll() {
        boolean success = manager.SaveAll();
        if (success) {
            JOptionPane.showMessageDialog(this, "오늘 공부한 내용 저장 성공", "자동 저장", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "저장 중 오류 발생", "자동 저장", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void Statistic() {
        if(manager.CorrectRate.isEmpty()){
            JOptionPane.showMessageDialog(this,manager.userName+"님의 학습률은 0%입니다.","정답률",JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int count = 0;
        double total = 0.0;
        for (double d : manager.CorrectRate) {
            total = total + d;
            count++;
        }
        double result = (double) total / count;
        JOptionPane.showMessageDialog(this, manager.userName + "님은 " + result * 100 + "%의 정답률로 학습하고 계십니다.", "정답률", JOptionPane.INFORMATION_MESSAGE);
    }
}
