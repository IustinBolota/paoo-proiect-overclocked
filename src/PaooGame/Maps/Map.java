package PaooGame.Maps;

import PaooGame.Graphics.Assets;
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
    public void MapDraw(Graphics g){
        g.drawImage(Assets.bg_lv1, 0, 0, refLink.GetWidth(), refLink.GetHeight(), null);
        g.drawImage(Assets.buildings_lv1, 0, 0, refLink.GetWidth(), refLink.GetHeight(), null);
        for(int i=0; i<tileMap.length; i++){
            for(int j=0; j<tileMap[i].length; j++){
                if(tileMap[i][j]!=-1) {
                    Tile tmp = Tile.tiles[tileMap[i][j]];
                    if(tmp != null){
                        tmp.Draw(g, j * Tile.TILE_WIDTH, i * Tile.TILE_HEIGHT);
                    }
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
        Tile t = Tile.tiles[tileMap[x][y]];
        return t;
    }

    /*! \fn private void MapInit()
        \brief Initializeaza matricea de Tile-uri intr-un fisier.

        Metoda este declarata privat deoarece trebuie apelata doar in metoda InitGame()
     */
    public void MapInit(String filename)throws IOException {
        int rows = refLink.GetHeight() / Tile.TILE_HEIGHT;
        int columns = refLink.GetWidth() / Tile.TILE_WIDTH;

        tileMap = new int[rows][columns];
        File matrix = new File("src/PaooGame/Tiles/"+filename);
        if(!matrix.exists()){
            BufferedWriter bw = new BufferedWriter(new FileWriter(matrix));
            for(int i = 0; i<rows; i++) {
                for (int j = 0; j < columns; j++) {
                    tileMap[i][j] = -1;
                    bw.write("-1");
                    if (j < columns - 1){
                        bw.write(" ");
                    }
                }
                bw.newLine();
            }
            bw.close();
        }
    }

    /*! \fn private void MapLoad(String filename)
        \brief Citeste matricea din fisierul al carui nume este dat ca argument.

        Metoda este declarata privat deoarece trebuie apelata doar in metoda InitGame()
     */
    public void MapLoad(String filename) throws IOException{
        int rows = refLink.GetHeight() / Tile.TILE_HEIGHT;
        int columns = refLink.GetWidth() / Tile.TILE_WIDTH;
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
}