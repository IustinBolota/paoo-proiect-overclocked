package PaooGame.Tiles;

import PaooGame.Graphics.Assets;

/*! \class public class GrassTile extends Tile
    \brief Abstractizeaza notiunea de dala de tip iarba.
 */
public class RocketUpTile extends Tile
{
    /*! \fn public GrassTile(int id)
        \brief Constructorul de initializare al clasei

        \param id Id-ul dalei util in desenarea hartii.
     */
    public RocketUpTile(int id)
    {
        /// Apel al constructorului clasei de baza
        super(Assets.rocket_up, id);
        Tile.tiles[id] = this;
    }
}
