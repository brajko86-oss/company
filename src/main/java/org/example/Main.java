package org.example;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Persistence;
import org.example.model.Company;
import org.example.model.Contract;
import org.example.model.Person;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        EntityManagerFactory emf = Persistence.createEntityManagerFactory("library");
        EntityManager em = emf.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        tx.begin();

        Contract contract = new Contract(LocalDate.of(2026, 1, 1), 3, BigDecimal.valueOf(2000));
        Contract contract1 = new Contract(LocalDate.of(2026, 1, 1), 1, BigDecimal.valueOf(3000));

        Person person = new Person();
        person.setName("John");

        Person person1 = new Person();
        person1.setName("Jane");

        Person person2 = new Person();
        person2.setName("Delete");

        Company company = new Company();
        company.setName("Oracle");

        Company company1 = new Company();
        company1.setName("Mike");

        person.addContract(contract);
        person1.addContract(contract);
        person1.addContract(contract1);
        person2.addContract(contract1);
        company.addContract(contract);
        company.addContract(contract1);
        company1.addContract(contract1);

        em.persist(contract);
        em.persist(contract1);
        em.persist(person);
        em.persist(person1);
        em.persist(person2);
        em.persist(company);
        em.persist(company1);
        tx.commit();

        getContractList(em);

        tx.begin();
        Person p = em.find(Person.class, person.getId());
        p.setName("Zvonimir");
        System.out.println("Updated name: " + p.getName());

        Person p2 = em.find(Person.class, person2.getId());
        if (p2 != null) {
            for (Contract c : new HashSet<>(p2.getContracts())) {
                c.getPersons().remove(p2);
                p2.getContracts().remove(c);
            }
            em.remove(p2);
        }

        tx.commit();

        getContractList(em);

        try {
            tx.begin();
            em.persist(contract);
            tx.commit();
        } catch (Exception e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            e.printStackTrace();
        } finally {
            em.close();
            emf.close();
        }
    }

    private static void getContractList(EntityManager em) {
        List<Contract> contracts =
                em.createQuery("select c from Contract c", Contract.class)
                        .getResultList();

        for (Contract c : contracts) {
            System.out.println("Contract " + c.getId());
            System.out.println("  wage: " + c.getWage());

            for (Person p : c.getPersons()) {
                System.out.println("    Person: " + p.getName());
            }

            for (Company co : c.getCompanies()) {
                System.out.println("    Company: " + co.getName());
            }
        }
    }
}