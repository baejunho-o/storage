package SwingProject;

public class Word {
    public String eng;
    public String kor;

    public Word(String eng, String kor){
        this.eng = eng;
        this.kor = kor;
    }

    public boolean equals(Object obj){
        if(obj instanceof Word){
            Word word = (Word)obj;
            return word.eng.equals(this.eng) && (word.kor.equals(this.kor));
        }else{
            return false;
        }
    }

    @Override
    public int hashCode() {
        return eng.hashCode();
    }

    @Override
    public String toString() {
        return eng+"\t"+kor;
    }
}