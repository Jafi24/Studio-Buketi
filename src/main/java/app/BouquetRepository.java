package app;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class BouquetRepository {

    public BouquetRepository() {
        ensureImageColumnExists();
    }

    // Гарантира, че таблица bouquets има колона 'image' и запълва снимки по подразбиране
    private void ensureImageColumnExists() {
        try {
            Connection conn = Connect.getConnection();
            try (PreparedStatement ps = conn.prepareStatement("ALTER TABLE bouquets ADD COLUMN image TEXT DEFAULT 'bouquet.png'")) {
                ps.executeUpdate();
                // Ако колоната току-що е създадена, задаваме различни картинки на наличните букети
                assignDefaultImages(conn);
            } catch (SQLException ignored) {
                // Колона 'image' вече съществува
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void assignDefaultImages(Connection conn) {
        String[] imgs = {"sharenirozi.png", "bouquet.png", "funiq.png"};
        String selectSql = "SELECT id FROM bouquets";
        String updateSql = "UPDATE bouquets SET image = ? WHERE id = ?";
        try (PreparedStatement sel = conn.prepareStatement(selectSql);
             ResultSet rs = sel.executeQuery();
             PreparedStatement upd = conn.prepareStatement(updateSql)) {
            int i = 0;
            while (rs.next()) {
                upd.setString(1, imgs[i % imgs.length]);
                upd.setInt(2, rs.getInt("id"));
                upd.executeUpdate();
                i++;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // 1. SELECT всички букети
    public List<Bouquet> getAll() {
        List<Bouquet> list = new ArrayList<>();
        String sql = "SELECT id, name, price, category, image FROM bouquets";
        try {
            Connection conn = Connect.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // 2. SELECT WHERE по категория
    public List<Bouquet> getByCategory(String category) {
        if (category == null || category.equals("Всички категории")) {
            return getAll();
        }
        List<Bouquet> list = new ArrayList<>();
        String sql = "SELECT id, name, price, category, image FROM bouquets WHERE category = ?";
        try {
            Connection conn = Connect.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, category);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        list.add(mapRow(rs));
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // 3. SELECT WHERE name LIKE ? (по въведена стойност от потребителя)
    public List<Bouquet> searchByName(String keyword, String category) {
        List<Bouquet> list = new ArrayList<>();
        boolean filterByCat = category != null && !category.equals("Всички категории");
        String sql = filterByCat
                ? "SELECT id, name, price, category, image FROM bouquets WHERE name LIKE ? AND category = ?"
                : "SELECT id, name, price, category, image FROM bouquets WHERE name LIKE ?";
        try {
            Connection conn = Connect.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, "%" + keyword.trim() + "%");
                if (filterByCat) {
                    ps.setString(2, category);
                }
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        list.add(mapRow(rs));
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // 4. INSERT нов букет (за Админ)
    public boolean insert(Bouquet bouquet) {
        String sql = "INSERT INTO bouquets (name, price, category, image) VALUES (?, ?, ?, ?)";
        try {
            Connection conn = Connect.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, bouquet.getName());
                ps.setDouble(2, bouquet.getPrice());
                ps.setString(3, bouquet.getCategory());
                ps.setString(4, bouquet.getImage() != null ? bouquet.getImage() : "bouquet.png");
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // 5. UPDATE цена / данни на букет (за Админ)
    public boolean update(Bouquet bouquet) {
        String sql = "UPDATE bouquets SET name = ?, price = ?, category = ?, image = ? WHERE id = ?";
        try {
            Connection conn = Connect.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, bouquet.getName());
                ps.setDouble(2, bouquet.getPrice());
                ps.setString(3, bouquet.getCategory());
                ps.setString(4, bouquet.getImage());
                ps.setInt(5, bouquet.getId());
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // 6. DELETE букет (за Админ)
    public boolean delete(int id) {
        String sql = "DELETE FROM bouquets WHERE id = ?";
        try {
            Connection conn = Connect.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, id);
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private Bouquet mapRow(ResultSet rs) throws SQLException {
        String img = rs.getString("image");
        if (img == null || img.isEmpty()) {
            img = "bouquet.png";
        }
        return new Bouquet(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getDouble("price"),
                rs.getString("category"),
                img
        );
    }
}