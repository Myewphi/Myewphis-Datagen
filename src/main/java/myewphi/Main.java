package myewphi;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class Main {
    public Main() { }

    public static final String templatesDir = new File("files/templates").getAbsoluteFile().toString();
    public static final String templateValuesDir = new File("files/template_values").getAbsoluteFile().toString();
    public static final String generatedDir = new File("files/generated").getAbsoluteFile().toString();

    static void main() throws IOException {
        System.out.println("Hello, World!");

        Object[] templateValuesPaths = Files.find(Path.of(templateValuesDir), Integer.MAX_VALUE,
                (_, attributes) -> attributes.isRegularFile()).toArray();
        Object[] templatePaths = Files.find(Path.of(templatesDir), Integer.MAX_VALUE,
                (_, attributes) -> attributes.isRegularFile()).toArray();

        for(Object templateValuesPath : templateValuesPaths){
            for(Object templatePath : templatePaths){
                String shortPath = templatePath.toString().replace(templatesDir, "");
                try {
                    WriteJson(ReadJson(templateValuesPath.toString()), shortPath);
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }
        }
    }

    static JSONObject ReadJson(String dir){
        try {

            JSONParser parser = new JSONParser();

            return (JSONObject) parser.parse(new FileReader(new File(dir).getAbsoluteFile()));

        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        } catch (ParseException e) {
            e.printStackTrace();
        }

        return null;
    }
    static void WriteJson(String jsonString, String dir){
        try (FileWriter file = new FileWriter(dir)) {


            file.write(jsonString);
            file.flush();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    static void ValidateFilepath(String dir) throws IOException {
        String pathWithoutFilename = dir.substring(0, dir.lastIndexOf("\\"));
        Files.createDirectories(Paths.get(pathWithoutFilename));
    }
    static String ApplyTemplatesToFilepath(JSONObject templateValues, String str){
        String newString = str;

        for(Object key : templateValues.keySet().toArray()){
            newString = newString.replace(key.toString(), templateValues.get(key).toString());
        }

        return newString;
    }
    static String ApplyTemplatesToString(JSONObject templateValues, String str){
        //cut string up
        str = str.replace("\\/", "/");
        String[] splits = str.split("#{2}");

        //apply corrections to string
        String newStr = "";
        for(String split : splits){
            String newSplit = split;
            if(templateValues.containsKey(split)){
                newSplit = templateValues.get(split).toString();
            }
            newStr = newStr.concat(newSplit);
        }

        return newStr;
    }

    static void WriteJson(JSONObject templateValues, String dir) throws IOException {
        String str = ApplyTemplatesToString(templateValues, ReadJson(templatesDir + dir).toJSONString());

        String newDir = ApplyTemplatesToFilepath(templateValues, generatedDir + dir);

        ValidateFilepath(newDir);
        WriteJson(str, newDir);
    }
}
