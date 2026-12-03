package controller;

import dao.CustomerDAO;
import model.Customer;

public class LoginController {

    private final CustomerDAO customerDAO;

    public LoginController() {
        this.customerDAO = new CustomerDAO();
    }

    public Customer loginById(String customerId) {
        if (customerId == null || customerId.isBlank()) {
            return null;
        }
        return customerDAO.findById(customerId.trim());
    }

    public String registerCustomer(String customerId, String firstName, String surname, String address) {
        if (customerId == null || customerId.isBlank()
                || firstName == null || firstName.isBlank()
                || surname == null || surname.isBlank()
                || address == null || address.isBlank()) {
            return "Please fill in Customer ID, First Name, Surname, and Address.";
        }

        String id = customerId.trim();
        if (customerDAO.findById(id) != null) {
            return "A customer with ID '" + id + "' already exists.";
        }

        Customer customer = new Customer(id, firstName.trim(), surname.trim(), address.trim());
        boolean saved = customerDAO.saveCustomer(customer);
        return saved ? "OK" : "Could not save customer to database.";
    }
}