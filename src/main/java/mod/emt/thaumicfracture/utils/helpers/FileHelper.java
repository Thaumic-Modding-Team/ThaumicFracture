package mod.emt.thaumicfracture.utils.helpers;

import mod.emt.thaumicfracture.ThaumicFracture;

import java.io.*;

public class FileHelper {

    public static void writeFromResource(String resourceLocation, File writeFile) {
        try {
            InputStream inputStream = ThaumicFracture.instance.getClass().getResourceAsStream(resourceLocation);
            BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));
            BufferedWriter writer = new BufferedWriter(new FileWriter(writeFile));

            String line;
            while ((line = reader.readLine()) != null) {
                writer.write(line);
                writer.newLine();
            }

            writer.close();
            reader.close();
            inputStream.close();
        } catch (Exception e) {
            ThaumicFracture.LOGGER.error(e);
        }
    }
}
