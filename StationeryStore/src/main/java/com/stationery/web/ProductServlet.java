package com.stationery.web;

import com.stationery.service.ProductService;
import com.stationery.model.Product;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonSyntaxException;

import javax.servlet.*;
import javax.servlet.http.*;
import javax.servlet.annotation.*;
import java.io.IOException;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

@WebServlet("/products")

public class ProductServlet extends HttpServlet {
    private static final Logger logger = Logger.getLogger(ProductServlet.class.getName());
    private ProductService productService;
    private Gson gson;
    
    @Override
    public void init() throws ServletException {
        productService = new ProductService();
        gson = new GsonBuilder()
                .setDateFormat("yyyy-MM-dd HH:mm:ss")
                .create();
        logger.info("ProductServlet initialized");
    }
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json; charset=UTF-8");
        PrintWriter out = response.getWriter();

        try {
            String sku = request.getParameter("sku");
            String idParam = request.getParameter("id");

            if (sku != null) {
                Product product = productService.getProductBySKU(sku);
                out.print(gson.toJson(product));
                return;
            }

            if (idParam != null) {
                int id = Integer.parseInt(idParam);
                Product product = productService.getProductById(id);
                out.print(gson.toJson(product));
                return;
            }

            // default: get all
            out.print(gson.toJson(productService.getAllProducts()));

        } catch (Exception e) {
            response.setStatus(500);
            out.print(gson.toJson(Map.of("error", e.getMessage())));
        }
    }
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        response.setContentType("application/json; charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();
        
        try {
            // Đọc JSON từ request body
            StringBuilder jsonBuilder = new StringBuilder();
            String line;
            while ((line = request.getReader().readLine()) != null) {
                jsonBuilder.append(line);
            }
            
            String jsonString = jsonBuilder.toString();
            logger.info("POST request JSON: " + jsonString);
            
            if (jsonString == null || jsonString.trim().isEmpty()) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.print(gson.toJson(Map.of("error", "Request body trống")));
                return;
            }
            
            Product product = gson.fromJson(jsonString, Product.class);
            
            // Log để debug
            logger.info("Parsed product: " + product.getProductName());
            logger.info("Image URL: " + product.getImageUrl());
            logger.info("Description: " + product.getDescription());
            logger.info("Price: " + product.getPrice());
            logger.info("Cost Price: " + product.getCostPrice());
            logger.info("Initial Stock: " + product.getInitialStock());
            
            // Validate required fields
            if (product.getSku() == null || product.getSku().trim().isEmpty()) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.print(gson.toJson(Map.of(
                    "success", false,
                    "errors", List.of("SKU không được để trống")
                )));
                return;
            }
            
            // Thêm sản phẩm mới
            Map<String, Object> result = productService.addProduct(product);
            
            if ((Boolean) result.get("success")) {
                response.setStatus(HttpServletResponse.SC_CREATED);
                out.print(gson.toJson(result));
                logger.info("Product added successfully: " + result.get("productId"));
            } else {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.print(gson.toJson(result));
                logger.warning("Product add failed: " + result.get("errors"));
            }
            
        } catch (JsonSyntaxException e) {
            logger.severe("JSON syntax error: " + e.getMessage());
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.print(gson.toJson(Map.of(
                "success", false,
                "errors", List.of("JSON không hợp lệ: " + e.getMessage())
            )));
        } catch (Exception e) {
            logger.severe("Error in doPost: " + e.getMessage());
            e.printStackTrace();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print(gson.toJson(Map.of(
                "success", false,
                "errors", List.of("Lỗi server: " + e.getMessage())
            )));
        }
    }
    
    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        response.setContentType("application/json; charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();
        
        try {
            String pathInfo = request.getPathInfo();
            if (pathInfo == null || !pathInfo.matches("/\\d+")) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.print(gson.toJson(Map.of("error", "ID sản phẩm không hợp lệ")));
                return;
            }
            
            int productId = Integer.parseInt(pathInfo.substring(1));
            logger.info("PUT request for product ID: " + productId);
            
            // Đọc JSON từ request body
            StringBuilder jsonBuilder = new StringBuilder();
            String line;
            while ((line = request.getReader().readLine()) != null) {
                jsonBuilder.append(line);
            }
            
            String jsonString = jsonBuilder.toString();
            logger.info("PUT request JSON: " + jsonString);
            
            if (jsonString == null || jsonString.trim().isEmpty()) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.print(gson.toJson(Map.of("error", "Request body trống")));
                return;
            }
            
            Product product = gson.fromJson(jsonString, Product.class);
            product.setProductId(productId);
            
            // Log để debug
            logger.info("Updating product ID: " + productId);
            logger.info("New Image URL: " + product.getImageUrl());
            logger.info("New Description: " + product.getDescription());
            
            // Cập nhật sản phẩm
            Map<String, Object> result = productService.updateProduct(product, 
                request.getRemoteUser() != null ? request.getRemoteUser() : "admin");
            
            if ((Boolean) result.get("success")) {
                out.print(gson.toJson(result));
                logger.info("Product updated successfully: " + productId);
            } else {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.print(gson.toJson(result));
                logger.warning("Product update failed: " + result.get("errors"));
            }
            
        } catch (NumberFormatException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.print(gson.toJson(Map.of("error", "ID sản phẩm không hợp lệ")));
        } catch (JsonSyntaxException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.print(gson.toJson(Map.of("error", "JSON không hợp lệ")));
        } catch (Exception e) {
            logger.severe("Error in doPut: " + e.getMessage());
            e.printStackTrace();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print(gson.toJson(Map.of("error", "Lỗi server: " + e.getMessage())));
        }
    }
    
    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        response.setContentType("application/json; charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();
        
        try {
            String pathInfo = request.getPathInfo();
            if (pathInfo == null || !pathInfo.matches("/\\d+")) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.print(gson.toJson(Map.of("error", "ID sản phẩm không hợp lệ")));
                return;
            }
            
            int productId = Integer.parseInt(pathInfo.substring(1));
            logger.info("DELETE request for product ID: " + productId);
            
            // Xóa sản phẩm
            Map<String, Object> result = productService.deleteProduct(productId, 
                request.getRemoteUser() != null ? request.getRemoteUser() : "admin");
            
            if ((Boolean) result.get("success")) {
                out.print(gson.toJson(result));
                logger.info("Product deleted successfully: " + productId);
            } else {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.print(gson.toJson(result));
                logger.warning("Product delete failed: " + result.get("errors"));
            }
            
        } catch (NumberFormatException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.print(gson.toJson(Map.of("error", "ID sản phẩm không hợp lệ")));
        } catch (Exception e) {
            logger.severe("Error in doDelete: " + e.getMessage());
            e.printStackTrace();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print(gson.toJson(Map.of("error", "Lỗi server: " + e.getMessage())));
        }
    }
}