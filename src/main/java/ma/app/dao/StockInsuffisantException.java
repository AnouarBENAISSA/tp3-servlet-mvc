package ma.app.dao;

public class StockInsuffisantException extends Exception {
    private final int stockDisponible;

    public StockInsuffisantException(String message, int stockDisponible) {
        super(message);
        this.stockDisponible = stockDisponible;
    }
    public int getStockDisponible() { return stockDisponible; }
}