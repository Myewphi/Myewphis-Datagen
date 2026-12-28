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

    public static String templatesDir;
    public static String templateValuesDir;
    public static String generatedDir;

    static void main() throws IOException {
        //grab our config json object or generate it if it does not exist
        File config = new File("config.json").getAbsoluteFile();
        if(!config.exists()){
            JSONObject newConfig = new JSONObject();
            newConfig.put("templates_filepath", "");
            newConfig.put("template_values_filepath", "");
            newConfig.put("gemerated_files_filepath", "");
            WriteJson(newConfig.toJSONString(), config.getAbsolutePath());
        }
        JSONObject configJson = ReadJson(config.getAbsolutePath());
        templatesDir = configJson.get("templates_filepath").toString();
        templateValuesDir = configJson.get("template_values_filepath").toString();
        generatedDir = configJson.get("gemerated_files_filepath").toString();

        //Grab json objects of our templates and template values
        Object[] templateValuesPaths = Files.find(Path.of(templateValuesDir), Integer.MAX_VALUE,
                (_, attributes) -> attributes.isRegularFile()).toArray();
        Object[] templatePaths = Files.find(Path.of(templatesDir), Integer.MAX_VALUE,
                (_, attributes) -> attributes.isRegularFile()).toArray();

        //go through every template path for every template value and generate our files
        for(Object templateValuesPath : templateValuesPaths){
            for(Object templatePath : templatePaths){
                String shortPath = templatePath.toString().replace(templatesDir, "");
                try {
                    GenerateFilesFromTemplates(ReadJson(templateValuesPath.toString()), shortPath);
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
    static String ApplyTemplatesToString(JSONObject templateValues, String str){
        String newString = str;

        for(Object key : templateValues.keySet().toArray()){
            newString = newString.replace(key.toString(), templateValues.get(key).toString());
        }

        return newString;
    }

    static void GenerateFilesFromTemplates(JSONObject templateValues, String dir) throws IOException {
        String str = ApplyTemplatesToString(templateValues, ReadJson(templatesDir + dir).toJSONString());

        String newDir = ApplyTemplatesToString(templateValues, generatedDir + dir);

        ValidateFilepath(newDir);
        WriteJson(str, newDir);
    }
}
