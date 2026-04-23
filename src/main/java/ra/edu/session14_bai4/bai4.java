package ra.edu.session14_bai4;

public class bai4 {
    public void reserveProduct(Long productId, int quantity) {
        Session session = HibernateUtils.getSessionFactory().openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            Product product = session.get(
                    Product.class,
                    productId,
                    LockMode.PESSIMISTIC_WRITE // khóa chống tranh chấp
            );
            if (product.getStock() < quantity) {
                throw new RuntimeException("Hết hàng");
            }
            // trừ stock tạm
            product.setStock(product.getStock() - quantity);
            session.update(product);
            // tạo order tạm
            Order order = new Order();
            order.setProductId(productId);
            order.setQuantity(quantity);
            order.setStatus("PENDING");
            order.setExpireTime(LocalDateTime.now().plusMinutes(15));
            session.save(order);
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            System.out.println("Lỗi: " + e.getMessage());
        } finally {
            session.close();
        }
    }
}
