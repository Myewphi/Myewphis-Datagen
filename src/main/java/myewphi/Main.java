package myewphi;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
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
        System.out.println("Starting DataGen...");

        //grab our config json object or generate it if it does not exist
        File config = new File("config.json").getAbsoluteFile();
        if(!config.exists()){
            JSONObject newConfig = new JSONObject();
            newConfig.put("templates_filepath", "");
            newConfig.put("template_values_filepath", "");
            newConfig.put("gemerated_files_filepath", "");
            WriteJson(newConfig.toJSONString(), config.getAbsolutePath());

            System.out.println("Config file generated! Please configure before running program again.");

            return;
        }
        JSONObject configJson = ReadJson(config.getAbsolutePath());
        templatesDir = configJson.get("templates_filepath").toString();
        templateValuesDir = configJson.get("template_values_filepath").toString();
        generatedDir = configJson.get("generated_files_filepath").toString();

        System.out.println("Config file found...");

        //Grab json objects of our templates and template values
        Object[] templateValuesPaths = Files.find(Path.of(templateValuesDir), Integer.MAX_VALUE,
                (_, attributes) -> attributes.isRegularFile()).toArray();
        Object[] templatePaths = Files.find(Path.of(templatesDir), Integer.MAX_VALUE,
                (_, attributes) -> attributes.isRegularFile()).toArray();

        //go through every template path for every template value and generate our files
        for(Object templateValuesPath : templateValuesPaths){

            System.out.println(templateValuesPath);

            for(Object templatePath : templatePaths){

                System.out.println(templatePath);

                String shortPath = templatePath.toString().replace(templatesDir, "");
                try {
                    GenerateFilesFromTemplates(ReadJson(templateValuesPath.toString()), shortPath);
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }
        }

        System.out.println("DataGen Complete!!!");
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
    static BufferedImage ApplyTemplatesToImage(JSONArray palettePaths, BufferedImage img) throws IOException {
        //iterate through every pixel by going through every x and y in width and height
        for(int x = 0; x < img.getWidth(); x++){
            for(int y = 0; y < img.getHeight(); y++){
                //iterate through every palette using palette paths
                for(Object palettePath : palettePaths){
                    BufferedImage palette = ImageIO.read(new File((String) palettePath));

                    //match colors of palette to currently selected pixel to see if we should recolor
                    for(int i = 0; i < palette.getWidth(); i++){
                        if(palette.getRGB(i, 0) == img.getRGB(x, y)){
                            img.setRGB(x, y, palette.getRGB(i, 1));
                            //once we find a color to swap, we no longer need to iterate through the rest of the palette
                            break;
                        }
                    }
                }
            }
        }

        return img;
    }

    static void GenerateFilesFromTemplates(JSONObject templateValues, String dir) throws IOException {

        String newDir = ApplyTemplatesToString((JSONObject) templateValues.get("values"), generatedDir + dir);

        String fileType = dir.substring(dir.lastIndexOf(".") + 1);

        switch(fileType){
            case "json" -> {
                String jsonString = ReadJson(templatesDir + dir).toJSONString();
                String str = ApplyTemplatesToString((JSONObject) templateValues.get("values"), jsonString);

                //if templates apply no changes, skip this file
                if(jsonString.equals(str) && newDir.equals(generatedDir + dir)){
                    return;
                }

                ValidateFilepath(newDir);
                WriteJson(str, newDir);
            }
            case "png" -> {
                //if no changes to filepath, skip this file
                if(newDir.equals(generatedDir + dir)){
                    return;
                }

                BufferedImage image = ImageIO.read(new File(templatesDir + dir));

                ValidateFilepath(newDir);
                ImageIO.write(ApplyTemplatesToImage((JSONArray) templateValues.get("palettes"), image), "png", new File(newDir));
            }
            default -> {
                //if not applicable filetype, do nothing
            }
        }
    }
}
