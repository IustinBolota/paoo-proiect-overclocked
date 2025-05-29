package PaooGame.Maps;

import PaooGame.Graphics.Camera;
import PaooGame.RefLinks;
import PaooGame.Tiles.Tile;

import java.awt.*;
import java.util.List;
import java.io.*;
import java.util.*;

public class MapLvlInterm {
    private RefLinks refLink;
    private int width;
    private int height;
    private int[][] tileMap;

    static Point playerStart = null;
    Point portalPoint = null;

    private static final int LAB_TILE_WIDTH = 50;
    private static final int LAB_TILE_HEIGHT = 50;


    public MapLvlInterm(RefLinks refLink) throws IOException {
        this.refLink = refLink;
        MapInit("harta_nivel_interm.txt");
    }

    public void Update() {

    }

    /*! \fn public void MapDraw(Graphics g, Camera camera)
        \brief Deseneaza harta labirintului pe ecran.
     */
    public void MapDraw(Graphics g, Camera camera) {
        g.setColor(Color.black);
        g.fillRect(0, 0, refLink.GetWidth(), refLink.GetHeight());

        int startCol = (int)(camera.getX() / LAB_TILE_WIDTH);
        int endCol = (int)((camera.getX() + camera.getBounds().width) / LAB_TILE_WIDTH) + 1;
        int startRow = (int)(camera.getY() / LAB_TILE_HEIGHT);
        int endRow = (int)((camera.getY() + camera.getBounds().height) / LAB_TILE_HEIGHT) + 1;

        for (int row = startRow; row < endRow; row++) {
            if (row < 0 || row >= tileMap.length) continue;

            for (int col = startCol; col < endCol; col++) {
                if (col < 0 || col >= tileMap[row].length) continue;

                Tile tile = Tile.tiles[tileMap[row][col]];
                if (tile != null) {
                    int drawX = col * LAB_TILE_WIDTH - (int) camera.getX();
                    int drawY = row * LAB_TILE_HEIGHT - (int) camera.getY();
                    tile.Draw(g, drawX, drawY, LAB_TILE_WIDTH, LAB_TILE_HEIGHT);

                }
            }
        }
    }

    public Tile GetTile(int x, int y) {
        if (x < 0 || y < 0 || y >= tileMap.length || x >= tileMap[0].length) {
            return null;
        }
        return Tile.tiles[tileMap[y][x]];
    }

    public void MapInit(String filename) throws IOException {
        int rows = refLink.GetHeight() / LAB_TILE_HEIGHT;
        int columns = (refLink.GetWidth() / LAB_TILE_WIDTH) * 5 / 4;

        if (rows % 2 == 0) rows--;
        if (columns % 2 == 0) columns--;

        this.width = refLink.GetWidth() * 5 / 4;
        this.height = refLink.GetHeight();
        tileMap = new int[rows][columns];

        // se initializeaza toata harta cu perete
        for (int i = 0; i < rows; i++) {
            Arrays.fill(tileMap[i], 1);
        }

        // se alege un punct de start valid si central pentru erou
        Random rand = new Random();
        int startX, startY;
        do {
            startX = ((columns / 3) + rand.nextInt(columns / 3)) | 1; // impar
            startY = ((rows / 3) + rand.nextInt(rows / 3)) | 1;
        } while (startX >= columns - 1 || startY >= rows - 1);
        /// doar pt testare trecere de la niv intermediar la niv 3
        //tileMap[startY + 1][startX] = 7;

        // DFS pentru generare labirint
        boolean[][] visited = new boolean[rows][columns];
        Deque<Point> stack = new ArrayDeque<>();
        List<Point> visitedTiles = new ArrayList<>();

        tileMap[startY][startX] = 0;
        visited[startY][startX] = true;
        stack.push(new Point(startX, startY));
        visitedTiles.add(new Point(startX, startY));

        int[][] directions = {{0, -2}, {0, 2}, {-2, 0}, {2, 0}};

        while (!stack.isEmpty()) {
            Point current = stack.peek();
            List<int[]> neighbors = new ArrayList<>();

            for (int[] dir : directions) {
                int nx = current.x + dir[0];
                int ny = current.y + dir[1];
                if (ny > 0 && ny < rows - 1 && nx > 0 && nx < columns - 1 && !visited[ny][nx]) {
                    neighbors.add(dir);
                }
            }

            if (neighbors.isEmpty()) {
                stack.pop();
            } else {
                int[] dir = neighbors.get(rand.nextInt(neighbors.size()));
                int nx = current.x + dir[0];
                int ny = current.y + dir[1];
                tileMap[current.y + dir[1] / 2][current.x + dir[0] / 2] = 0;
                tileMap[ny][nx] = 0;
                visited[ny][nx] = true;
                stack.push(new Point(nx, ny));
                visitedTiles.add(new Point(nx, ny));
            }
        }

        // se alege cel mai indepartat tile de start ca portal
        playerStart = new Point(startX, startY);
        Point portal = null;
        int maxDist = -1;
        for (Point p : visitedTiles) {
            if (p.equals(playerStart)) continue;
            int dist = Math.abs(p.x - playerStart.x) + Math.abs(p.y - playerStart.y);
            if (dist > maxDist) {
                maxDist = dist;
                portal = p;
            }
        }

        if (portal == null) {
            portal = new Point(playerStart.x, playerStart.y + 2); // in caz de eroare
        }

        tileMap[portal.y][portal.x] = 7;


        // adaugare powerup-uri
        Set<Point> forbidden = new HashSet<>();
        forbidden.add(playerStart);
        forbidden.add(portal);

        List<Point> freeTiles = new ArrayList<>();
        for (Point p : visitedTiles) {
            if (!forbidden.contains(p)) {
                freeTiles.add(p);
            }
        }

        Collections.shuffle(freeTiles); // se amesteca pentru alegeri random
        if (freeTiles.size() >= 2) {
            Point powerup1 = freeTiles.get(0);
            Point powerup2 = freeTiles.get(1);

            tileMap[powerup1.y][powerup1.x] = 8;
            tileMap[powerup2.y][powerup2.x] = 9;
        }


        // scrie matricea si pozitiile in fisier
        File matrix = new File("src/PaooGame/Tiles/" + filename);
        BufferedWriter bw = new BufferedWriter(new FileWriter(matrix));

        bw.write(rows + " " + columns);
        bw.newLine();

        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < columns; j++) {
                bw.write(Integer.toString(tileMap[i][j]));
                if (j < columns - 1) bw.write(" ");
            }
            bw.newLine();
        }

        bw.write("PLAYER " + playerStart.x + " " + playerStart.y);
        bw.newLine();
        bw.write("PORTAL " + portal.x + " " + portal.y);
        bw.newLine();
        bw.write("POWERUP1 " + freeTiles.get(0).x + " " + freeTiles.get(0).y);
        bw.newLine();
        bw.write("POWERUP2 " + freeTiles.get(1).x + " " + freeTiles.get(1).y);
        bw.newLine();


        bw.close();
    }

    public void removeTileAt(int x, int y) {
        if (x >= 0 && x < height && y >= 0 && y < width)
            tileMap[y][x] = 0;
    }

    public int getWidth() { return width; }
    public int getHeight() { return height; }

    public int getTileHeight() {
        return LAB_TILE_HEIGHT;
    }

    public int getTileWidth() {
        return LAB_TILE_WIDTH;
    }

    public static int getPlayerStartX() {
        return playerStart.x;
    }

    public static int getPlayerStartY() {
        return playerStart.y;
    }
}
