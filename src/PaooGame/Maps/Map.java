package PaooGame.Maps;

import PaooGame.Graphics.Assets;
import PaooGame.Graphics.Camera;
import PaooGame.RefLinks;
import PaooGame.Tiles.Tile;

import java.awt.*;
import java.io.*;

/*! \class public class Map
    \brief Implementeaza notiunea de harta a jocului.
 */
public class Map
{
    private RefLinks refLink;   /// /!< O referinte catre un obiect "shortcut", obiect ce contine o serie de referinte utile in program./
    private int width;          /// /!< Latimea hartii in numar de dale./
    private int height;         /// /!< Inaltimea hartii in numar de dale./
    private int [][] tileMap;     /// /!< Referinta catre o matrice cu codurile dalelor ce vor construi harta./

    /*! \fn public Map(RefLinks refLink)
        \brief Constructorul de initializare al clasei.

        \param refLink O referinte catre un obiect "shortcut", obiect ce contine o serie de referinte utile in program.
     */
    public Map(RefLinks refLink) throws IOException {
        /// Retine referinta "shortcut".
        this.refLink = refLink;
        MapInit("harta_nivel1.txt");
        ///incarca harta de start. Functia poate primi ca argument id-ul hartii ce poate fi incarcat.
        MapLoad("harta_nivel1.txt");
    }

    /*! \fn public  void Update()
        \brief Actualizarea hartii in functie de evenimente (un copac a fost taiat)
     */
    public  void Update()
    {

    }

    /*! \fn private void MapDraw()
    \brief Deseneaza harta pe baza matricei de id-uri ale tile-urilor

    Metoda este declarata privat deoarece trebuie apelata doar in metoda Draw()
 */
    public void MapDraw(Graphics g, Camera camera){

        // Aplicăm transformarea camerei
        //camera.apply((Graphics2D) g);

        g.drawImage(Assets.bg_lv1, -(int)camera.getX(), -(int)camera.getY(), refLink.GetWidth() * 2, refLink.GetHeight(), null);
        g.drawImage(Assets.buildings_lv1, -(int)camera.getX(), -(int)camera.getY(), refLink.GetWidth() * 2, refLink.GetHeight(), null);

        //System.out.println("Camera X: " + camera.getX() + " Y: " + camera.getY());
        //System.out.println("Camera Bounds: " + camera.getBounds().width + "x" + camera.getBounds().height);

        // Calculăm tile-urile vizibile pe baza poziției camerei
        int startCol = (int)(camera.getX() / Tile.TILE_WIDTH);
        int endCol = (int)((camera.getX() + camera.getBounds().width) / Tile.TILE_WIDTH) + 1;
        int startRow = (int)(camera.getY() / Tile.TILE_HEIGHT);
        int endRow = (int)((camera.getY() + camera.getBounds().height) / Tile.TILE_HEIGHT) + 1;

        //System.out.println("StartCol: "+startCol+" EndCol: "+endCol);
        //System.out.println("StartRow: "+startRow+" EndRow: "+endRow);

        for (int row = startRow; row < endRow; row++) {
            if (row < 0 || row >= tileMap.length) continue;

            for (int col = startCol; col < endCol; col++) {
                if (col < 0 || col >= tileMap[row].length) continue;

                Tile tile = Tile.tiles[tileMap[row][col]];
                if (tile != null) {
                    // Offsetam desenul cu pozitia camerei
                    int drawX = col * Tile.TILE_WIDTH - (int) camera.getX();
                    int drawY = row * Tile.TILE_HEIGHT - (int) camera.getY();
                    tile.Draw(g, drawX, drawY);
                }
            }
        }
    }


    /*! \fn public Tile GetTile(int x, int y)
        \brief Intoarce o referinta catre dala aferenta codului din matrice de dale.

        In situatia in care dala nu este gasita datorita unei erori ce tine de cod dala, coordonate gresite etc se
        intoarce o dala predefinita (ex. grassTile, mountainTile)
     */
    public Tile GetTile(int x, int y)
    {
        if (x < 0 || y < 0 || y >= tileMap.length || x >= tileMap[0].length) {
            /// TODO
            System.out.println("Trebuie returnat un tile gol");
        }
        Tile t = Tile.tiles[tileMap[y][x]];
        return t;
    }

    /*! \fn private void MapInit()
        \brief Initializeaza matricea de Tile-uri intr-un fisier.

        Metoda este declarata privat deoarece trebuie apelata doar in metoda InitGame()
     */
    public void MapInit(String filename)throws IOException {
        int rows = refLink.GetHeight() / Tile.TILE_HEIGHT;
        int columns = (refLink.GetWidth() / Tile.TILE_WIDTH) *2;

        this.width = refLink.GetWidth()*2;
        this.height = refLink.GetHeight();


        tileMap = new int[rows][columns];
        File matrix = new File("src/PaooGame/Tiles/"+filename);
        BufferedWriter bw = new BufferedWriter(new FileWriter(matrix));
        for(int i = 0; i<rows; i++) {
            for (int j = 0; j < columns; j++) {
                tileMap[i][j] = 0;
            }
        }

        for(int j=columns/3-10; j<columns/3+4;j++){
            tileMap[rows-11][j]=2;
        }
        tileMap[rows-11][columns/3-11]=4;
        tileMap[rows-10][columns/3-11]=4;
        tileMap[rows-10][columns/3-12]=4;

        for(int i=rows-8; i<rows; i++){
            for(int j=0;j<columns; j++){
                tileMap[i][j]=1;
            }
        }

        for(int j=0; j<columns/3-10; j++){
            tileMap[rows-9][j]=2;
        }

        for(int j=columns/3+4; j<columns/3*2-3; j++){
            tileMap[rows-8][j]=2;
        }

        tileMap[rows-9][columns/3*2-6]=4;
        tileMap[rows-9][columns/3*2-5]=4;
        tileMap[rows-9][columns/3*2-4]=4;
        tileMap[rows-10][columns/3*2-4]=4;
        tileMap[rows-10][columns/3*2-5]=4;
        tileMap[rows-11][columns/3*2-4]=4;

        for(int j=columns/3*2-3; j<columns/3*2+6; j++){
            tileMap[rows-12][j]=2;
            for(int i=rows-11; i<rows; i++){
                tileMap[i][j]=1;
            }
        }

        for(int j=columns/3*2+6; j<columns/3*2+10;j++){
            for(int i=rows-8; i<rows; i++){
                tileMap[i][j]=0;
            }
        }

        for(int i=rows-10; i<rows; i++) {
            for(int j=columns/3-10; j<columns/3+4;j++){
                tileMap[i][j]=1;
            }
        }

        for(int j=columns/3*2+10; j<columns;j++){
            tileMap[rows-9][j]=2;
        }

        tileMap[rows-10][columns-1]=5;
        tileMap[rows-11][columns-1]=3;

        for(int i = 0; i<rows; i++) {
            for (int j = 0; j < columns; j++) {
                bw.write(Integer.toString(tileMap[i][j]));
                if (j < columns - 1){
                    bw.write(" ");
                }
            }
            bw.newLine();
        }
        bw.close();
    }

    /*! \fn private void MapLoad(String filename)
        \brief Citeste matricea din fisierul al carui nume este dat ca argument.

        Metoda este declarata privat deoarece trebuie apelata doar in metoda InitGame()
     */
    public void MapLoad(String filename) throws IOException{
        int rows = refLink.GetHeight() / Tile.TILE_HEIGHT;
        int columns = (refLink.GetWidth() / Tile.TILE_WIDTH) * 2;
        tileMap = new int[rows][columns];

        File matrix = new File("src/PaooGame/Tiles/"+filename);
        BufferedReader br = new BufferedReader(new FileReader(matrix));
        for(int i=0; i<rows; i++){
            String[] line = br.readLine().split(" ");
            for(int j=0; j<columns; j++){
                tileMap[i][j] = Integer.parseInt(line[j]);
            }
        }
    }


    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }
}