import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class SimpleWebServer {

    public static void main(String[] args) {
        int port = 1989;

        try {
            ServerSocket serverSocket = new ServerSocket(port);
            System.out.println("Web sunucusu " + port + " portunda başlatıldı. Tarayıcıdan http://localhost:" + port + " adresine gidin.");

            while (true) {
                Socket clientSocket = serverSocket.accept();
                System.out.println("Yeni bir tarayıcı bağlandı: " + clientSocket.getInetAddress().getHostAddress());

                ClientHandler handler = new ClientHandler(clientSocket);
                new Thread(handler).start();
            }
        } catch (Exception e) {
            System.err.println("Sunucu hatası: " + e.getMessage());
            e.printStackTrace();
        }
    }
}

class ClientHandler implements Runnable {
    private final Socket clientSocket;

    public ClientHandler(Socket socket) {
        this.clientSocket = socket;
    }

    @Override
    public void run() {
        try {
            InputStreamReader isr = new InputStreamReader(clientSocket.getInputStream());
            BufferedReader reader = new BufferedReader(isr);

            OutputStream outputStream = clientSocket.getOutputStream();
            PrintWriter writer = new PrintWriter(outputStream);

            String requestLine = reader.readLine();
            System.out.println("Tarayıcıdan gelen istek: " + requestLine);

            String adSoyad = "Efe EKMEKCİ";
            String ogrenciNo = "1240505075";
            String biyografi = "2005 yılında Bursa'da doğdum. Yazılım mühendisliği alanındaki eğitimime Kırklareli Üniversitesi'nde devam etmekteyim. " +
                    "Özellikle Java dilinde backend geliştirme ve ağ programlama temelleri üzerine kendimi geliştiriyorum. " +
                    "Teknolojiye olan merakım, beni sürekli yeni şeyler öğrenmeye ve bu gibi projeler geliştirmeye teşvik ediyor.Bu web sunucusu projesi, teorik ağ bilgilerimi pratiğe dökmem için harika bir fırsat oldu. Boş zamanlarımda açık kaynaklı projeleri inceleyerek kendimi geliştirmeye çalışıyorum.";

            String htmlContent = "<!DOCTYPE html>" +
                    "<html lang='tr'>" +
                    "<head>" +
                    "<meta charset='UTF-8'>" +
                    "<title>Ödev Sayfası</title>" +
                    "<style>" +
                    "body { font-family: Arial, sans-serif; background-color: #f0f8ff; color: #333; margin: 40px; }" +
                    "div.container { background-color: #ffffff; padding: 20px; border-radius: 8px; box-shadow: 0 4px 8px rgba(0,0,0,0.1); }" +
                    "h1 { color: #0056b3; }" +
                    "h2 { color: #007bff; }" +
                    "p { font-size: 1.1em; line-height: 1.6; color: #555; }" +
                    "</style>" +
                    "</head>" +
                    "<body>" +
                    "<div class='container'>" +
                    "<h1>" + adSoyad + "</h1>" +
                    "<h2>" + ogrenciNo + "</h2>" +
                    "<p>" + biyografi + "</p>" +
                    "</div>" +
                    "</body>" +
                    "</html>";

            writer.println("HTTP/1.1 200 OK");
            writer.println("Content-Type: text/html; charset=utf-8");
            writer.println("Content-Length: " + htmlContent.getBytes(StandardCharsets.UTF_8).length);
            writer.println();
            writer.println(htmlContent);
            writer.flush();

            System.out.println("Cevap başarıyla gönderildi.");

            writer.close();
            reader.close();
            clientSocket.close();

        } catch (Exception e) {
            System.err.println("İstemci işlenirken hata: " + e.getMessage());
        }
    }
}