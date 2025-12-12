package dhkthn.identityservice.utils;

public class DistinguishEmailAndUsername {
    public static boolean isEmail(String username){
        String regex = "^[\\w-_.+%]+@[\\w]+\\.[\\w]{2,}";
        return username.matches(regex);
    }
}
