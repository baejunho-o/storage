package SwingProject;

import java.io.*;
import java.util.*;
import java.time.LocalDate;

public class VocManager {
    String userName;
    List<Word> voc = new ArrayList<>();
    Set<Word> incorrects = new HashSet<>();
    List<Double> CorrectRate = new ArrayList<>();

    public VocManager(String userName) {
        this.userName = userName;
    }

    boolean addWord(Word word) {
        voc.add(word);
        return true;
    }

    String makeVoc(String fileName) {
        try (Scanner scan = new Scanner(new File(fileName))) {
            while (scan.hasNextLine()) {
                String str = scan.nextLine();
                String[] temp = str.split("\t");
                this.addWord(new Word(temp[0].trim(), temp[1].trim()));
            }
            return fileName+"불러오기 성공!";

        } catch (FileNotFoundException e) {
            return "파일을 불러올 수 없습니다.\n파일명을 확인하세요.";
        }
    }

    public List<Word> searchVoc(String sWord) {
        List<Word> list = new ArrayList<>();
        sWord = sWord.trim();
        boolean flag = false;
        for (Word word : voc) {
            if (word != null) {
                if (word.eng.indexOf(sWord) == 0) {
                    flag = true;
                    list.add(word);
                }
            }
        }
        if (!flag) {
            System.out.println("단어장에 등록되어 있지 않습니다.");
        }
        return list;
    }

    public boolean WordSave(String pathname){
        try {
            File file = new File(pathname);
            try(FileWriter filewriter = new FileWriter(file)){
                for(Word word : voc){
                    filewriter.write(word.toString()+"\n");
                }
            }
        }catch (IOException e){
            return false;
        }
        return true;
    }

    public void WordLoad(String filename, String path){
        if(!voc.isEmpty()){
            voc.clear();
        }else{
            File file = new File(path);
            try(Scanner sc = new Scanner(file);PrintWriter pw = new PrintWriter("res/"+filename)){
                voc.clear();
                while(sc.hasNextLine()){
                    String str = sc.nextLine();
                    String[] temp = str.split("\t");
                    addWord(new Word(temp[0].trim(),temp[1].trim()));
                }
                for(Word word : voc){
                    pw.println(word);
                    pw.flush();
                }
            }catch(FileNotFoundException e){
                System.out.println("");
            }
            voc.stream().forEach(System.out::println);
        }
    }

    public void addIncorrects(Word word){
        incorrects.add(word);
    }

    public boolean SaveIncorrects(String filename) {
        try(FileWriter filewriter = new FileWriter("res/"+filename+".txt")) {
            for(Word word : incorrects){
                filewriter.write(word.toString()+"\n");
            }
        } catch (IOException e) {
            return false;
        }
        return true;
    }

    public boolean SaveAll(){
        String today = LocalDate.now().toString();
        try(FileWriter filewriter = new FileWriter("res/"+today+"단어장.txt")){
            for(Word word : voc){
                filewriter.write(word.toString()+"\n");
            }
        }catch (IOException e){
            return false;
        }
        try(FileWriter filewriter = new FileWriter("res/"+today+"오답노트.txt")){
            for(Word word : incorrects){
                filewriter.write(word.toString()+"\n");
            }
        }catch(IOException e){
            return false;
        }
        return true;
    }

    public void addCorrectRate(double correctNum){
        CorrectRate.add(correctNum);
    }


}

