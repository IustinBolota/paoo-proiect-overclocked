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

    private static final int LAB_TILE_WIDTH = 50;
    private static final int LAB_TILE_HEIGHT = 50;


    public MapLvlInterm(RefLinks refLink) throws IOException {
        this.refLink = refLink;
        MapInit("harta_nivel_interm.txt");
        MapLoad("harta_nivel_interm.txt");
    }

    public void Update() {

    }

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
        int columns = (refLink.GetWidth() / LAB_TILE_WIDTH) * 2;

        // dimensiunile trebuie sa fie impare pentru labirint valid
        if (rows % 2 == 0) rows--;
        if (columns % 2 == 0) columns--;

        this.width = refLink.GetWidth() * 2;
        this.height = refLink.GetHeight();
        tileMap = new int[rows][columns];

        // initial se umple toata matricea cu pereti
        for (int i = 0; i < rows; i++)
            Arrays.fill(tileMap[i], 0);

        // DFS pentru generare labirint
        boolean[][] visited = new boolean[rows][columns];
        Random rand = new Random();
        Deque<Point> stack = new ArrayDeque<>();

        int startX = 1, startY = 1;
        tileMap[startY][startX] = 1;
        visited[startY][startX] = true;
        stack.push(new Point(startX, startY));

        int[][] directions = { {0, -2}, {0, 2}, {-2, 0}, {2, 0} };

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
                tileMap[current.y + dir[1]/2][current.x + dir[0]/2] = 1; // elimină peretele
                tileMap[ny][nx] = 1; // marchează noua celulă
                visited[ny][nx] = true;
                stack.push(new Point(nx, ny));
            }
        }

        // Scrie in fisier
        File matrix = new File("src/PaooGame/Tiles/" + filename);
        BufferedWriter bw = new BufferedWriter(new FileWriter(matrix));

        bw.write(rows + " " + columns); // scriu dimensiunile in fisier
        bw.newLine();


        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < columns; j++) {
                bw.write(Integer.toString(tileMap[i][j]));
                if (j < columns - 1) bw.write(" ");
            }
            bw.newLine();
        }
        bw.close();
    }




    public void MapLoad(String filename) throws IOException {
        File matrix = new File("src/PaooGame/Tiles/" + filename);
        BufferedReader br = new BufferedReader(new FileReader(matrix));

        String[] size = br.readLine().split(" ");
        int rows = Integer.parseInt(size[0]);
        int columns = Integer.parseInt(size[1]);
        tileMap = new int[rows][columns];

        for (int i = 0; i < rows; i++) {
            String[] line = br.readLine().split(" ");
            for (int j = 0; j < columns; j++) {
                tileMap[i][j] = Integer.parseInt(line[j]);
            }
        }
    }

    public int getWidth() { return width; }
    public int getHeight() { return height; }

    public int getTileHeight() {
        return LAB_TILE_HEIGHT;
    }

    public int getTileWidth() {
        return LAB_TILE_WIDTH;
    }
}
