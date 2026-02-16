module com.hilos.pspftpsmtp {
    requires javafx.controls;
    requires javafx.fxml;
    requires org.apache.commons.net;
    requires java.desktop;


    opens com.hilos.pspftpsmtp to javafx.fxml;
    exports com.hilos.pspftpsmtp;
}