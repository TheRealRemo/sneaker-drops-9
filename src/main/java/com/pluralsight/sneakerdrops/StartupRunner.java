package com.pluralsight.sneakerdrops;

import com.pluralsight.sneakerdrops.data.BrandRepository;
import com.pluralsight.sneakerdrops.data.SneakerRepository;
import com.pluralsight.sneakerdrops.models.Brand;
import com.pluralsight.sneakerdrops.models.Sneaker;
import com.pluralsight.sneakerdrops.service.SneakerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.Scanner;

@Component
public class StartupRunner implements CommandLineRunner {

    private final SneakerService sneakerService; // also injected, so we can seed data

    @Autowired
    public StartupRunner(SneakerService sneakerService) {
        this.sneakerService = sneakerService;
    }


    @Override
    public void run(String... args) {
        sneakerService.seedIfEmpty();
        Scanner scanner = new Scanner(System.in);
        boolean running = true;
        while (running) {
            System.out.println("\n=== Sneaker Drops ===");
            System.out.println("1) List all sneakers");
            System.out.println("2) Find by Model");
            System.out.println("3) Find by Title");
            System.out.println("4) Find by Release Year");
            System.out.println("5) Find by Release Year And Max Price");
            System.out.println("6) Add New Sneaker");
            System.out.println("7.) Update Sneaker Price");
            System.out.println("0) Quit");
            System.out.print("Choose: ");

            switch (scanner.nextInt()) {
                case 1 -> listSneakers();
                case 2 -> findByModel(scanner);
                case 5 -> findMaxPriceAndYear(scanner);
                case 6 -> addSneaker(scanner);
                case 7 -> updatePrice(scanner);
                case 8 -> deleteSneaker(scanner);
                case 0 -> running = false;
                default -> System.out.println("Unknown option.");
            }

        }
    }

    private void listSneakers() {
        System.out.println("You have " + sneakerService.count() + " sneakers:");
        for (Sneaker s : sneakerService.allSneakers()) {
            System.out.println(s.getId() + ".) " + s.getBrand().getName() + " - " + s.getModel() + " (" + s.getPrice() + ")");
        }
    }

    private void listBrands() {
        for (Brand b : sneakerService.allBrands()) {
            System.out.println(
                    b.getId() + ": " + b.getName()
            );
        }

    }

    private void findByModel(Scanner scanner) {
        scanner.nextLine();
        System.out.println("Model: ");
        String model = scanner.nextLine();

        for (Sneaker sneaker : sneakerRepository.findByModelContaining(model)) {
            System.out.println(sneaker.getModel());
        }
    }

    private void findMaxPriceAndYear(Scanner scanner) {
        scanner.nextLine();
        System.out.println("Enter Max Price: ");
        double price = scanner.nextDouble();
        System.out.println("Enter Max Year: ");
        int year = scanner.nextInt();

        for (Sneaker sneaker : sneakerRepository.searchMaxPriceAndMaxYear(price, year)) {
            System.out.println(sneaker.getModel() + ", " + sneaker.getReleaseYear() + ", " + sneaker.getPrice());
        }

    }

    private void addSneaker(Scanner scanner) {
        scanner.nextLine();
        System.out.println("Brand ID: ");
        listBrands();
        System.out.println("Enter ID: ");
        Long id = scanner.nextLong();
        Brand brand = brandRepository.findById(id).orElseThrow(() -> new RuntimeException("No Brand found with ID" + id));
        System.out.print("Enter model: ");
        String model = scanner.nextLine();
        System.out.print("Enter price: ");
        double price = scanner.nextDouble();
        System.out.print("Enter release year: ");
        int year = scanner.nextInt();

        Sneaker sneaker = new Sneaker(model, price, year, brand);
        sneakerRepository.save(sneaker);
        System.out.println(sneaker.getModel() + " added!");
    }

    private void updatePrice(Scanner scanner) {
        scanner.nextLine();
        System.out.println("Enter ID: ");
        Long id = scanner.nextLong();
        Sneaker sneaker = sneakerRepository.findById(id).orElseThrow(() -> new RuntimeException("No sneaker with ID" + id));
        System.out.println("Enter Price: ");
        double price = scanner.nextDouble();
        sneaker.setPrice(price);
        sneakerRepository.save(sneaker);
        System.out.println("Updated!");

    }

    private void deleteSneaker(Scanner scanner) {
        scanner.nextLine();
        System.out.println("Enter ID:");
        Long id = scanner.nextLong();
        if (sneakerRepository.existsById(id)) {
            sneakerRepository.deleteById(id);
            System.out.println("Deleted.");
        } else {
            System.out.println("No Sneaker with that ID.");
        }
    }


}
