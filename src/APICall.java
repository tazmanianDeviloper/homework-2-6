import java.io.FileWriter;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class APICall {

    private static final Map<String, LocalDateTime> searchHistory=new HashMap<>();

    private static final Map<String, Integer> SEARCH_FREQUENCY=new HashMap<>();

    // 4. Reading file with Reg-ex.
    private static void regExExtraction(String word, String file){
        Pattern pattern=Pattern.compile(word,Pattern.CASE_INSENSITIVE);
        Matcher matcher=pattern.matcher(file);

        int i=0;
        while (matcher.find()){
            i++;
        }

        // 5.
        SEARCH_FREQUENCY.put(word,i);

        // 6.
        searchHistory.put(word, LocalDateTime.now());

    }

    public static void main(String[] args){

        // 1. and 2. Fetching data from an API and Handling exceptions.
        HttpClient client=HttpClient.newHttpClient();
        HttpRequest request=null;
        try{
            request=HttpRequest.newBuilder()
                    .uri(new URI("https://api.artic.edu/api/v1/artworks"))
                    .GET()
                    .build();
        }
        catch (URISyntaxException e){
            System.out.println("There was a problem with your URL: "+e);
        }

        HttpResponse<String> response;
        try{

            response=client.send(request, HttpResponse.BodyHandlers.ofString());
            if(response.statusCode()>299){
                System.out.println("The URL is correct but there is no data, because: " + response.statusCode());
            }else {
                // 3. Writing the results to a file.
                System.out.println("This is the data in that API:" + response.body());
                // Good block
                String file="data.json";
                try(FileWriter writer=new FileWriter(file)){
                    writer.write(response.body());
                }

                String fileContent =Files.readString(Paths.get(file));
                System.out.println("This is the content in the file: "+ fileContent);

                regExExtraction("Jonas", fileContent);
                regExExtraction("Photography", fileContent);
                regExExtraction("colorfulness", fileContent);
//                regExExtraction("Boston", fileContent);

                // 5. Printing the results (search frequency, or number of times it was searched, or both)
                for(Map.Entry<String, Integer>field:SEARCH_FREQUENCY.entrySet()){
                    System.out.println(field.getKey()+":"+field.getValue());
                }

                // 6: Print search history with timestamps
                System.out.println("\nSearch History:");
                for (Map.Entry<String, LocalDateTime> entry : searchHistory.entrySet()) {
                    System.out.println(entry.getKey() + ": " + entry.getValue());
                }

            }
        } catch (InterruptedException | IOException e) {
            System.out.println("The server connection was interrupted"+e);
        }

    }
}
