package application;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.PriorityQueue;

public class Main extends Application {
    private static int headLength = 0;
    private static int actualfileLength;
    private static double rate = 0;
    private static String headerAsString = "";
    private static int frq[];
    private static byte[] bytes_in_file;
    private static int number_different_bytes = 0;
    private static PriorityQueue<HuffmanNode> heap;
    private static HuffmanNode huffmanTreeRoot;
    private static ArrayList<Node> huffmanCodes;
    private static File inputUnCompressionFile, inputDeCompressionFile;
    private static String typeFile = "";
    private static String headerLength = "";
    private static String dataLength = "";

    private static byte[] headerInByteArray;
    private static String headerInByteString;
    private static int headerCounter;

    @Override
    public void start(Stage stage) {
        stage.setTitle("Compressor System");

        // Top Section: Title
        Label title = new Label("Compressor System");
        title.setFont(new Font("Arial", 30));
        title.setTextFill(Color.BLACK);
        title.setStyle("-fx-font-weight: bold;");

        HBox titleBox = new HBox(title);
        titleBox.setAlignment(Pos.CENTER);
        titleBox.setPadding(new Insets(20));

        // Center Section: Compressor and Decompressor Panels
        Label compressorLabel = new Label("Compressor:");
        compressorLabel.setFont(new Font("Arial", 20));
        compressorLabel.setStyle(" -fx-background-color: #5D6927;-fx-background-radius: 20px; -fx-text-fill: white; -fx-border-radius: 25px; -fx-padding: 10px 20px; -fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.2), 5, 0.3, 0, 3); -fx-transition: all 0.3s ease-in-out;");

        Button compFileChooser = new Button("Select File");
        compFileChooser.setStyle("-fx-font-family: 'Segoe UI'; -fx-font-size: 16px; -fx-background-color: #3F4A47; -fx-text-fill: white; -fx-border-radius: 25px; -fx-padding: 10px 20px; -fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.2), 5, 0.3, 0, 3); -fx-transition: all 0.3s ease-in-out;");

        // Mouse Entered: Slight scale-up effect and darker background
        compFileChooser.setOnMouseEntered(e -> {
            compFileChooser.setStyle("-fx-font-family: 'Segoe UI'; -fx-font-size: 16px; -fx-background-color: #3F4A47; -fx-text-fill: white; -fx-border-radius: 25px; -fx-padding: 10px 20px; -fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.3), 10, 0.3, 0, 5); -fx-scale-x: 1.05; -fx-scale-y: 1.05; -fx-transition: all 0.3s ease-in-out;");
        });

        // Mouse Exited: Reset to original style
        compFileChooser.setOnMouseExited(e -> {
            compFileChooser.setStyle("-fx-font-family: 'Segoe UI'; -fx-font-size: 16px; -fx-background-color: #3F4A47; -fx-text-fill: white; -fx-border-radius: 25px; -fx-padding: 10px 20px; -fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.2), 5, 0.3, 0, 3); -fx-scale-x: 1.0; -fx-scale-y: 1.0; -fx-transition: all 0.3s ease-in-out;");
        });

        HBox compressorButtons = new HBox(10, compFileChooser);
        compressorButtons.setAlignment(Pos.CENTER);

        VBox compressorBox = new VBox(10, compressorLabel, compressorButtons);
        compressorBox.setAlignment(Pos.CENTER);

        Label decompressorLabel = new Label("Decompressor:");
        decompressorLabel.setFont(new Font("Arial", 20));
        decompressorLabel.setStyle(" -fx-background-color: #5D6927;-fx-background-radius: 20px; -fx-text-fill: white; -fx-border-radius: 25px; -fx-padding: 10px 20px; -fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.2), 5, 0.3, 0, 3); -fx-transition: all 0.3s ease-in-out;");
        Button decompFileChooser = new Button("Select File");
        decompFileChooser.setStyle("-fx-font-family: 'Segoe UI'; -fx-font-size: 16px; -fx-background-color: #3F4A47; -fx-text-fill: white; -fx-border-radius: 25px; -fx-padding: 10px 20px; -fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.2), 5, 0.3, 0, 3); -fx-transition: all 0.3s ease-in-out;");

        // Mouse Entered: Slight scale-up effect and darker background
        decompFileChooser.setOnMouseEntered(e -> {
            decompFileChooser.setStyle("-fx-font-family: 'Segoe UI'; -fx-font-size: 16px; -fx-background-color: #3F4A47; -fx-text-fill: white; -fx-border-radius: 25px; -fx-padding: 10px 20px; -fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.3), 10, 0.3, 0, 5); -fx-scale-x: 1.05; -fx-scale-y: 1.05; -fx-transition: all 0.3s ease-in-out;");
        });

        // Mouse Exited: Reset to original style
        decompFileChooser.setOnMouseExited(e -> {
            decompFileChooser.setStyle("-fx-font-family: 'Segoe UI'; -fx-font-size: 16px; -fx-background-color: #3F4A47; -fx-text-fill: white; -fx-border-radius: 25px; -fx-padding: 10px 20px; -fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.2), 5, 0.3, 0, 3); -fx-scale-x: 1.0; -fx-scale-y: 1.0; -fx-transition: all 0.3s ease-in-out;");
        });

        HBox decompressorButtons = new HBox(10, decompFileChooser);
        decompressorButtons.setAlignment(Pos.CENTER);

        VBox decompressorBox = new VBox(10, decompressorLabel, decompressorButtons);
        decompressorBox.setAlignment(Pos.CENTER);

        HBox centerBox = new HBox(50, compressorBox, decompressorBox);
        centerBox.setAlignment(Pos.CENTER);
        centerBox.setPadding(new Insets(20));

        // Bottom Section: Text Area and Exit Button
        TextArea dataArea = new TextArea();
        dataArea.setFont(new Font("Arial", 14));
        dataArea.setPromptText("Log output will appear here...");
        dataArea.setPrefHeight(350);
        dataArea.setStyle(
                "-fx-background-color: rgba(0, 0, 0, 0.1);-fx-border-radius: 10px;-fx-border-color: #bdbdbd;-fx-border-width: 2px;-fx-font-family: 'Segoe UI';-fx-font-size: 14px;-fx-text-fill: #333333;-fx-padding: 10px;-fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.2), 5, 0.3, 0, 3); " );

        Button exitButton = new Button("Exit");
        exitButton.setStyle("-fx-background-color: #e57373; -fx-text-fill: white; -fx-border-radius: 25px; -fx-font-size: 16px; -fx-padding: 7px 20px; -fx-transition: all 0.3s ease-in-out;");

        // Mouse Entered: Change background color and slightly scale up
        exitButton.setOnMouseEntered(e -> {
            exitButton.setStyle("-fx-background-color: #d32f2f; -fx-text-fill: white; -fx-border-radius: 25px; -fx-font-size: 16px; -fx-padding: 7px 20px; -fx-scale-x: 1.05; -fx-scale-y: 1.05; -fx-transition: all 0.3s ease-in-out;");
        });

        // Mouse Exited: Reset to original style
        exitButton.setOnMouseExited(e -> {
            exitButton.setStyle("-fx-background-color: #e57373; -fx-text-fill: white; -fx-border-radius: 25px; -fx-font-size: 16px; -fx-padding: 7px 20px; -fx-scale-x: 1.0; -fx-scale-y: 1.0; -fx-transition: all 0.3s ease-in-out;");
        });
        exitButton.setOnAction(e -> {
            Alert alert = new Alert(AlertType.INFORMATION);
            alert.setTitle("Exit");
            alert.setHeaderText(null);
            alert.setContentText("Thanks for using the application!\nGood Luck.");
            alert.showAndWait();
            System.exit(0);
        });

        HBox exitBox = new HBox(exitButton);
        exitBox.setAlignment(Pos.CENTER);
        exitBox.setPadding(new Insets(10));

        VBox bottomBox = new VBox(10, dataArea, exitBox);
        bottomBox.setPadding(new Insets(10));

        // Main Layout
        BorderPane root = new BorderPane();
        root.setTop(titleBox);
        root.setCenter(centerBox);
        root.setBottom(bottomBox);
        root.setStyle("-fx-background-image: url('file:///C:/Users/Lenovo/Desktop/HUFMAN/hufmaan.jpg');" + // Replace with your image path
                "-fx-background-size: cover;" +  // Scale image to cover entire background
                "-fx-background-position: center;" + // Center the image
                "-fx-background-repeat: no-repeat;"); // Prevent tiling


        // File Choosers
        FileChooser compFileChooserDialog = new FileChooser();
        compFileChooserDialog.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("All Files", "*.*"),
                new FileChooser.ExtensionFilter("Text Files", "*.txt"),
                new FileChooser.ExtensionFilter("Java Files", "*.java"),
                new FileChooser.ExtensionFilter("Web Files", ".html", ".css", ".js", ".php"),
                new FileChooser.ExtensionFilter("Image files", ".png", ".jpg"),
                new FileChooser.ExtensionFilter("Word files", "*.docx"),
                new FileChooser.ExtensionFilter("Pdf files", "*.pdf")
        );

        FileChooser decompFileChooserDialog = new FileChooser();
        decompFileChooserDialog.getExtensionFilters().add(new FileChooser.ExtensionFilter("Huffman Files", "*.huff"));

        // Handling Compression File Selection
        compFileChooser.setOnAction(e -> {
            inputUnCompressionFile = compFileChooserDialog.showOpenDialog(stage);
            if (inputUnCompressionFile != null) {
                if (inputUnCompressionFile.getName().endsWith(".huff")) {
                    dataArea.setText("Error: .huff files are not allowed for compression.");
                } else {
                    dataArea.setText("Compressor file selected: " + inputUnCompressionFile.getAbsolutePath());
                    comparison(stage, compressorButtons, decompressorButtons, dataArea);
                }
            }
        });


        // Handling Decompression File Selection
        decompFileChooser.setOnAction(e -> {
            inputDeCompressionFile = decompFileChooserDialog.showOpenDialog(stage);
            if (inputDeCompressionFile != null) {
                dataArea.setText("Decompressor file selected: " + inputDeCompressionFile.getAbsolutePath());
                try {
                    deCompressionFile(stage, decompressorButtons, compressorButtons);
                } catch (FileNotFoundException ex) {
                    throw new RuntimeException(ex);
                }
            }
        });

        Scene scene = new Scene(root, 800, 700);
        stage.setScene(scene);
        stage.show();
    }
    private void deCompressionFile(Stage stage, HBox hb, HBox hb2) throws FileNotFoundException {
        if (hb.getChildren().size() >=2) {
            hb.getChildren().remove(2); }

        if (hb2.getChildren().size() >=2) {
            hb2.getChildren().remove(1); }
        Button saveFile = new Button("Save file");
        saveFile.setStyle("-fx-font-family: 'Segoe UI'; -fx-font-size: 16px; -fx-background-color: #8B9A96; -fx-text-fill: #333333; -fx-border-radius: 25px; -fx-padding: 8px 17px; -fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.2), 5, 0.3, 0, 3); -fx-transition: all 0.3s ease-in-out;");

        // Mouse Entered: Slight scale-up effect and darker background
        saveFile.setOnMouseEntered(e -> {
            saveFile.setStyle("-fx-font-family: 'Segoe UI'; -fx-font-size: 16px; -fx-background-color: #8B9A96; -fx-text-fill: #333333; -fx-border-radius: 25px; -fx-padding: 8px 17px; -fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.3), 10, 0.3, 0, 5); -fx-scale-x: 1.05; -fx-scale-y: 1.05; -fx-transition: all 0.3s ease-in-out;");
        });

        // Mouse Exited: Reset to original style
        saveFile.setOnMouseExited(e -> {
            saveFile.setStyle("-fx-font-family: 'Segoe UI'; -fx-font-size: 16px; -fx-background-color: #8B9A96; -fx-text-fill: #333333; -fx-border-radius: 25px; -fx-padding: 8px 17px; -fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.2), 5, 0.3, 0, 3); -fx-scale-x: 1.0; -fx-scale-y: 1.0; -fx-transition: all 0.3s ease-in-out;");
        });


        hb.getChildren().add(saveFile);

        BufferdBinaryIn binaryReader = new BufferdBinaryIn(inputDeCompressionFile);

        saveFile.setOnAction(e -> {
            splitHeader(binaryReader);

            FileChooser fileChooser = new FileChooser();
            // Set extension filter
            FileChooser.ExtensionFilter extFilter = new FileChooser.ExtensionFilter(
                    typeFile + " files (*." + typeFile + ")", "*." + typeFile);
            fileChooser.getExtensionFilters().add(extFilter);
            File file = fileChooser.showSaveDialog(stage);

            if (file != null) {
                FileOutputStream out = null;
                try {
                    out = new FileOutputStream(file);
                    BufferdBinaryOut bout = new BufferdBinaryOut(out);

                    Long longDataLength = Long.parseLong(dataLength);
                    int length = Integer.parseInt(headerLength);

                    StringBuilder headerAsStringBuilder = new StringBuilder("");
                    for (int i = 0; i < length; i++) {
                        boolean b = binaryReader.readBoolean();
                        if (b)
                            headerAsStringBuilder.append("1");
                        else
                            headerAsStringBuilder.append("0");
                    }
                    headerAsString = headerAsStringBuilder.toString();

                    HuffmanNode root = decodeHeader(); // Rebuilding Huffman tree
                    for (int i = 0; i < longDataLength; i++) {
                        HuffmanNode node = root;
                        while (!node.isLeaf()) {
                            boolean bit = binaryReader.readBoolean();
                            if (bit)
                                node = node.getRight();
                            else
                                node = node.getLeft();
                        }
                        bout.write(node.getVal());
                    }
                    bout.close();

                    // Show success alert after decompression
                    Alert successAlert = new Alert(AlertType.INFORMATION);
                    successAlert.setTitle("Decompression Successful");
                    successAlert.setHeaderText("Compression Completed Successfully!");
                    successAlert.setContentText("File decompressed successfully");
                    successAlert.showAndWait();

                } catch (FileNotFoundException ex) {
                    throw new RuntimeException(ex);
                } finally {
                    try {
                        if (out != null) {
                            out.close();
                        }
                    } catch (IOException ioe) {
                        System.out.println("Error while closing stream: " + ioe);
                    }
                }
            }
        });
    }



    private static String peek(int i) {
        if (i > headerAsString.length())
            return "";
        String r = headerAsString.substring(0, i);
        headerAsString = headerAsString.substring(i);
        return r;
    }

    private static HuffmanNode decodeHeader() {
        String st = peek(1);
        boolean n = st.equals("");
        if (n)
            return null;
        boolean isLeaf = st.equals("1");
        if (isLeaf) {
            byte b = (byte) ((Integer.parseInt(peek(8), 2)) - 128);
            return new HuffmanNode(b, -1, null, null, true);
        }
        return new HuffmanNode(decodeHeader(), decodeHeader());
    }

    private void splitHeader(BufferdBinaryIn binaryRead) {

        boolean n = true;

        while (n) {
            char c = (char) binaryRead.readByte();
            if (c == ':')
                n = false;
            else
                typeFile += c;
        }
        n = true;
        while (n) {
            char c = (char) binaryRead.readByte();
            if (c == ':')
                n = false;
            else
                headerLength += c;
        }

        n = true;
        while (n) {
            char c = (char) binaryRead.readByte();
            if (c == ':')
                n = false;
            else
                dataLength += c;
        }

    }

    private void comparison(Stage stage, HBox hb, HBox hb2, TextArea Data_txt) {
        number_different_bytes = 0;
        if (hb.getChildren().size() >=2) {
            hb.getChildren().remove(1); }

        if (hb2.getChildren().size() >=2) {
            hb2.getChildren().remove(1); }
        Button saveFile = new Button("Save file");
        saveFile.setStyle("-fx-font-family: 'Segoe UI'; -fx-font-size: 16px; -fx-background-color: #8B9A96; -fx-text-fill: #333333; -fx-border-radius: 25px; -fx-padding: 8px 17px; -fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.2), 5, 0.3, 0, 3); -fx-transition: all 0.3s ease-in-out;");

        // Mouse Entered: Slight scale-up effect and darker background
        saveFile.setOnMouseEntered(e -> {
            saveFile.setStyle("-fx-font-family: 'Segoe UI'; -fx-font-size: 16px; -fx-background-color: #8B9A96; -fx-text-fill: #333333; -fx-border-radius: 25px; -fx-padding: 8px 17px; -fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.3), 10, 0.3, 0, 5); -fx-scale-x: 1.05; -fx-scale-y: 1.05; -fx-transition: all 0.3s ease-in-out;");
        });

        // Mouse Exited: Reset to original style
        saveFile.setOnMouseExited(e -> {
            saveFile.setStyle("-fx-font-family: 'Segoe UI'; -fx-font-size: 16px;-fx-background-color: #8B9A96; -fx-text-fill: #333333; -fx-border-radius: 25px; -fx-padding: 8px 17px; -fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.2), 5, 0.3, 0, 3); -fx-scale-x: 1.0; -fx-scale-y: 1.0; -fx-transition: all 0.3s ease-in-out;");
        });
        String name_of_file = inputUnCompressionFile.getName().split("\\.")[1]; // get name file
        readFile(inputUnCompressionFile); // fill array bytes, frq, number_diff_char
        hb.getChildren().addAll(saveFile);
        Data_txt.setText(" _________________________________Input_File_Info_______________________________________"
                + "\nFile Path:" + inputUnCompressionFile.getAbsolutePath() + "  selected"
                + "\nFile length :" + inputUnCompressionFile.length() + "\nNumber of Distinguished Character: "
                + number_different_bytes
                + "\n _________________________________________________________________________________________");

        saveFile.setOnAction(e -> {
            FileChooser fileChooser = new FileChooser();
            // set extension filter to just .huff
            FileChooser.ExtensionFilter extFilter = new FileChooser.ExtensionFilter("huff files (*.huff)", "*.huff");
            fileChooser.getExtensionFilters().add(extFilter);
            File file = fileChooser.showSaveDialog(stage);
            if (file != null) {
                FileOutputStream outputStream = null;
                try {
                    outputStream = new FileOutputStream(file); // binary and bit stream to write in file
                    BufferdBinaryOut binaryStream = new BufferdBinaryOut(outputStream);
                    BitOutputStream bitOutputStream = new BitOutputStream(outputStream); // write string in file
                    initializePriorityQueue();
                    buildHuffmanTree();
                    getHeaderLength(huffmanTreeRoot);
                    headerAsString = "";
                    headerInByteArray = new byte[headLength / 8];
                    headerCounter = 0;
                    bitOutputStream.writeH(new StringBuilder(name_of_file + ":" + headLength + ":"));
                    buildHeader(huffmanTreeRoot, binaryStream);
                    fillByteArrayHeader();
                    huffmanCodes = addCode(huffmanTreeRoot);
                    writeCompressedData(bitOutputStream, binaryStream);
                    actualfileLength = (int) file.length();  // length of new file
                    rate = ((double) (bytes_in_file.length - actualfileLength) / bytes_in_file.length) * 100;
                    String ratio = rate + "";
                    if (ratio.length() > 5) {
                        ratio = ratio.substring(0, 5);
                    }

                    Data_txt.setText(
                            " ________________________________Input_File_Info_________________________________________"
                                    + "\nInput File information" + "\nFile Path:"
                                    + inputUnCompressionFile.getAbsolutePath() + "  selected" + "\nFile length :"
                                    + inputUnCompressionFile.length() + "\nNumber of Distinguished Character: "
                                    + number_different_bytes
                                    + "\n ___________________________Compressed_File_Info______________________________________________"
                                    + "\nCompressed File Information " + "\nFile Head Length : " + headLength
                                    + "\n Actual Data Length : " + actualfileLength + "\nCompression Rate : " + ratio
                                    + "%"
                                    + "\n"
                                    + "\n ___________________________Header____________________________________________________________"
                                    + "\n" + headerInByteString + "\n"
                                    + "\n __________________________________THE TREE__________________________________________");
                    Data_txt.setText(Data_txt.getText() + "\n" + "byte  --> frequency --> Huffman code" + "\n");
                    for (int i = 0; i < huffmanCodes.size(); i++) {
                        Data_txt.setText(Data_txt.getText() + "\n(" + (char) huffmanCodes.get(i).getVal().getVal() + ") --> "
                                + huffmanCodes.get(i).getVal().getFreq() + " --> " + huffmanCodes.get(i).gethCode()
                                + "\n");
                    }

                    // Show success alert after compression
                    showComparisonSuccessAlert();

                } catch (FileNotFoundException ex) {
                    throw new RuntimeException(ex);
                } catch (IOException ex) {
                    throw new RuntimeException(ex);
                } finally {
                    try {
                        if (outputStream != null) {
                            outputStream.close();
                        }
                    } catch (IOException ioe) {
                        System.out.println("Error while closing stream: " + ioe);
                    }

                }
            }
        });
    }

    // Method to show a success alert after comparison (compression)
    private void showComparisonSuccessAlert() {
        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle("Compression Successful");
        alert.setHeaderText("Compression Completed Successfully!");
        alert.setContentText("The file has been successfully compressed and saved.");
        alert.showAndWait();
    }

    private void fillByteArrayHeader() {
        headerInByteString = "";

        headerInByteArray = new byte[headerAsString.length() / 8];
        for (int i = 0; i < headerInByteArray.length; i++) {
            String byteString = headerAsString.substring(i * 8, (i * 8) + 8);
            headerInByteArray[i] = (byte) Integer.parseInt(byteString, 2);
        }

        headerInByteString = new String(headerInByteArray, StandardCharsets.UTF_8);
    }


    private void writeCompressedData(BitOutputStream bitStream, BufferdBinaryOut binaryStreamOut) throws IOException {

        StringBuilder s = new StringBuilder("");

        for (int i = 0; i < bytes_in_file.length; i++) //Covert all bytes in file to the new huffman code
            for (int j = 0; j < huffmanCodes.size(); j++)
                if ((bytes_in_file[i]) == huffmanCodes.get(j).getVal().getVal()) {
                    s.append(huffmanCodes.get(j).gethCode());
                    break;
                }
        bitStream.writeH(new StringBuilder(bytes_in_file.length + ":"));

        for (int i = 0; i < s.length(); i++) {
            if (s.charAt(i) == '1')
                binaryStreamOut.write(true);
            else if (s.charAt(i) == '0')
                binaryStreamOut.write(false);
        }
        // After write the file length in the compressed file, we Wrote the header.
        binaryStreamOut.close();  // print header + compress data
    }

    private static ArrayList<Node> addCode(HuffmanNode root) {
        ArrayList<Node> huffmanCodes = new ArrayList<Node>();
        String s = ("");
        addCode(root, s, huffmanCodes);
        return huffmanCodes;
    }

    private static void addCode(HuffmanNode root, String s, ArrayList<Node> huffmanCodes) {
        if (!(root.isLeaf())) {
            String sl = s + "0"; // 0 in left
            String sr = s + "1"; // 1 in right
            addCode(root.getLeft(), sl, huffmanCodes);
            addCode(root.getRight(), sr, huffmanCodes);
        } else {
            huffmanCodes.add(new Node(s.toString(), root)); // add node of list with new code
        }
    }

    private static void buildHeader(HuffmanNode huffmanTreeRoot, BufferdBinaryOut bos) throws IOException {
        if (huffmanTreeRoot.isLeaf()) { //if node leaf print "1 value of node " else print "0"
            bos.write(true);
            String byteInBinaryAsString = convertByteToBitString(huffmanTreeRoot.getVal());
            headerAsString += byteInBinaryAsString;
            for (int i = 0; i < byteInBinaryAsString.length(); i++) {
                if (byteInBinaryAsString.charAt(i) == '1') {
                    bos.write(true);
                } else {
                    bos.write(false);
                }
            }
            return;
        } else {
            headerAsString += "0";
            bos.write(false);
        }
        buildHeader(huffmanTreeRoot.getLeft(), bos);
        buildHeader(huffmanTreeRoot.getRight(), bos);
    }

    private static String convertByteToBitString(byte b) { // convert byte to bits in string
        StringBuilder sb = new StringBuilder();
        for (int i = 7; i >= 0; --i) {
            sb.append(b >>> i & 1);
        }
        return sb.toString();
    }

    private static void getHeaderLength(HuffmanNode huffmanTreeRoot) {
        if (huffmanTreeRoot == null)
            return;
        if (huffmanTreeRoot.isLeaf()) {
            headLength += 9;
            return;
        } else {
            headLength++;
            getHeaderLength(huffmanTreeRoot.getLeft());
            getHeaderLength(huffmanTreeRoot.getRight());
        }
    }

    private static void readFile(File file) {
        bytes_in_file = new byte[(int) file.length()];
        //read file in bytes
        try (FileInputStream inputStream = new FileInputStream(file)) {
            inputStream.read(bytes_in_file);
        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        frq = new int[256];
        for (int i = 0; i < bytes_in_file.length; i++)
            frq[bytes_in_file[i] + 128]++; //byte can take is from -128 to 127.

        for (int i = 0; i < frq.length; i++)
            if (frq[i] > 0)
                number_different_bytes++;   // if freq[i] > 0 this mean a new byte in file

    }

    private static void initializePriorityQueue() { // Time = O(n*log n)
        heap = new PriorityQueue<HuffmanNode>();

        for (int i = 0; i < frq.length; i++)
            if (frq[i] > 0)
                heap.add(new HuffmanNode(frq[i], (byte) i, true));
    }

    private static void buildHuffmanTree() {  // n*log n
        while (heap.size() > 1) {
            HuffmanNode node = new HuffmanNode(0);
            HuffmanNode left = (HuffmanNode) heap.poll(); //log n
            HuffmanNode right = (HuffmanNode) heap.poll();
            node.addLift(left);
            node.addRight(right);
            node.setFreq(left.getFreq() + right.getFreq());
            heap.add(node);
        }

        huffmanTreeRoot = (HuffmanNode) heap.peek();

    }

    public static void main(String[] args) {
        launch();
    }
}
