package org.sid.customerservice.commonapi.commands;

public class UpdateCustomerCommand extends BaseCommand<String> {
    private final String name;
    private final String address;
    private final String email;
    private final String phone;

    public UpdateCustomerCommand(String id, String name, String address, String email, String phone) {
        super(id);
        this.name = name;
        this.address = address;
        this.email = email;
        this.phone = phone;
    }

    public String getName() {
        return name;
    }

    public String getAddress() {
        return address;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }
}
