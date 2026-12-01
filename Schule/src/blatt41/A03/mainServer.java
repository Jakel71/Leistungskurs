package blatt41.A03;

public class mainServer {
    public static void main(String[] args) {
        String message = "";
        try {
            int port = 6767;
            RegisterServer server = new RegisterServer(port,message);

            while(true) {
                server.start();
                System.out.println("\n\n---------- NEW SESSION -----------");
            }
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }
}
