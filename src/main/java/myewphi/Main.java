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

    static void LoadConfigs(){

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

    static void WriteJson(JSONObject templateValues, String dir) throws IOException {
        //cut template values out of template string
        String jsonString = ReadJson(templatesDir + dir).toJSONString();
        jsonString = jsonString.replace("\\/", "/");
        String[] splits = jsonString.split("#{2}");

        //apply template value replacements to json string
        String newJsonString = "";
        for(String str : splits){
            String newString = str;
            if(templateValues.containsKey(str)){
                newString = templateValues.get(str).toString();
            }
            newJsonString = newJsonString.concat(newString);
        }

        //apply template value replacements to filepath
        String newDir = generatedDir + dir;
        for(Object key : templateValues.keySet().toArray()){
            newDir = newDir.replace(key.toString(), templateValues.get(key).toString());
        }

        //create directory path to new file if directory does not exist
        String pathWithoutFilename = newDir.substring(0, newDir.lastIndexOf("\\"));
        Files.createDirectories(Paths.get(pathWithoutFilename));

        //write new file
        try (FileWriter file = new FileWriter(newDir)) {


            file.write(newJsonString);
            file.flush();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
