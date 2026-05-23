package com.example;

import com.example.model.Equipement;
import com.example.model.Reservation;
import com.example.model.Salle;
import com.example.model.Utilisateur;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;
import java.time.LocalDateTime;

/**
 * Classe principale du TP3 JPA/Hibernate.
 * Démontre :
 *  1. Relations OneToMany / ManyToOne avec cascade
 *  2. Suppression orpheline (orphanRemoval = true)
 *  3. Relation ManyToMany entre Salle et Equipement
 */
public class App {

    public static void main(String[] args) {

        EntityManagerFactory emf = Persistence.createEntityManagerFactory("gestion-reservations");

        try {
            System.out.println("\n========================================");
            System.out.println("  Test 1 : Relations & cascade");
            System.out.println("========================================");
            testRelationsEtCascade(emf);

            System.out.println("\n========================================");
            System.out.println("  Test 2 : Suppression orpheline");
            System.out.println("========================================");
            testSuppressionOrpheline(emf);

            System.out.println("\n========================================");
            System.out.println("  Test 3 : Relation ManyToMany");
            System.out.println("========================================");
            testRelationManyToMany(emf);

        } finally {
            emf.close();
        }
    }

    // ------------------------------------------------------------------
    // Test 1 : création d'un utilisateur + salle + réservation en cascade
    // ------------------------------------------------------------------
    private static void testRelationsEtCascade(EntityManagerFactory emf) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();

            Utilisateur utilisateur = new Utilisateur("Dupont", "Jean", "jean.dupont@example.com");
            Salle salle = new Salle("Salle A101", 30);
            salle.setDescription("Salle de réunion équipée d'un projecteur");

            Reservation reservation = new Reservation(
                LocalDateTime.now().plusDays(1),
                LocalDateTime.now().plusDays(1).plusHours(2),
                "Réunion d'équipe"
            );

            // Établissement des relations bidirectionnelles
            utilisateur.addReservation(reservation);
            salle.addReservation(reservation);

            // La réservation est persistée en cascade via l'utilisateur
            em.persist(salle);
            em.persist(utilisateur);
            em.persist(reservation);

            

            em.getTransaction().commit();
            System.out.println("✔ Entités créées avec succès.");

            em.clear();

            Utilisateur u = em.find(Utilisateur.class, utilisateur.getId());
            System.out.println("Utilisateur récupéré : " + u);
            System.out.println("Nombre de réservations : " + u.getReservations().size());

            Salle s = em.find(Salle.class, salle.getId());
            System.out.println("Salle récupérée : " + s);
            System.out.println("Nombre de réservations : " + s.getReservations().size());

        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            e.printStackTrace();
        } finally {
            em.close();
        }
    }

    // ------------------------------------------------------------------
    // Test 2 : orphanRemoval — retirer une réservation supprime la ligne en base
    // ------------------------------------------------------------------
    private static void testSuppressionOrpheline(EntityManagerFactory emf) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();

            Utilisateur utilisateur = new Utilisateur("Martin", "Sophie", "sophie.martin@example.com");
            Salle salle1 = new Salle("Salle B102", 20);
            Salle salle2 = new Salle("Salle C103", 15);
            em.persist(salle1);
            em.persist(salle2);

            Reservation r1 = new Reservation(
                LocalDateTime.now().plusDays(2),
                LocalDateTime.now().plusDays(2).plusHours(1),
                "Entretien"
            );
            Reservation r2 = new Reservation(
                LocalDateTime.now().plusDays(3),
                LocalDateTime.now().plusDays(3).plusHours(2),
                "Formation"
            );

            utilisateur.addReservation(r1);
            utilisateur.addReservation(r2);
            salle1.addReservation(r1);
            salle2.addReservation(r2);

            em.persist(utilisateur);
            em.getTransaction().commit();
            System.out.println("✔ Utilisateur avec 2 réservations créé.");

            // Suppression orpheline
            em.getTransaction().begin();
            Utilisateur uMod = em.find(Utilisateur.class, utilisateur.getId());
            System.out.println("Réservations avant suppression : " + uMod.getReservations().size());

            Reservation aSupprimer = uMod.getReservations().get(0);
            Long idASupprimer = aSupprimer.getId();
            uMod.removeReservation(aSupprimer); // orphanRemoval → suppression automatique
           
            em.getTransaction().commit();

            em.clear();
            Utilisateur uApres = em.find(Utilisateur.class, utilisateur.getId());
            System.out.println("Réservations après suppression : " + uApres.getReservations().size());

            Reservation supprimee = em.find(Reservation.class, idASupprimer);
            System.out.println("La réservation existe encore en base ? " + (supprimee != null));

        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            e.printStackTrace();
        } finally {
            em.close();
        }
    }

    // ------------------------------------------------------------------
    // Test 3 : ManyToMany Salle ↔ Equipement
    // ------------------------------------------------------------------
    private static void testRelationManyToMany(EntityManagerFactory emf) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();

            Equipement projecteur = new Equipement("Projecteur", "Projecteur HD");
            Equipement ecran = new Equipement("Écran interactif", "Écran tactile 65 pouces");
            Equipement visio = new Equipement("Système de visioconférence", "Caméra HD + micro");

            Salle salleReunion = new Salle("Salle de réunion D104", 25);
            Salle salleFormation = new Salle("Salle de formation E205", 40);

            salleReunion.addEquipement(projecteur);
            salleReunion.addEquipement(visio);

            salleFormation.addEquipement(projecteur);
            salleFormation.addEquipement(ecran);

            // Les équipements sont persistés en cascade (CascadeType.PERSIST)
            em.persist(salleReunion);
            em.persist(salleFormation);

            em.getTransaction().commit();
            System.out.println("✔ Salles et équipements créés.");

            em.clear();

            // Vérification des relations
            Salle sr = em.find(Salle.class, salleReunion.getId());
            System.out.println("\n" + sr.getNom() + " — équipements :");
            sr.getEquipements().forEach(eq -> System.out.println("  - " + eq.getNom()));

            Salle sf = em.find(Salle.class, salleFormation.getId());
            System.out.println(sf.getNom() + " — équipements :");
            sf.getEquipements().forEach(eq -> System.out.println("  - " + eq.getNom()));

            // Requête JPQL : salles équipées d'un projecteur
            Equipement proj = em.createQuery(
                "SELECT e FROM Equipement e WHERE e.nom = :nom", Equipement.class)
                .setParameter("nom", "Projecteur")
                .getSingleResult();

            System.out.println("\nSalles avec un projecteur :");
            proj.getSalles().forEach(s -> System.out.println("  - " + s.getNom()));

            // Retrait d'un équipement d'une salle
            em.getTransaction().begin();
            sr.removeEquipement(proj);
            em.getTransaction().commit();

            em.clear();
            Salle srApres = em.find(Salle.class, salleReunion.getId());
            System.out.println("\nÉquipements de " + srApres.getNom() + " après retrait du projecteur :");
            srApres.getEquipements().forEach(eq -> System.out.println("  - " + eq.getNom()));

            // Le projecteur lui-même doit encore exister (pas de cascade REMOVE)
            Equipement projApres = em.find(Equipement.class, proj.getId());
            System.out.println("Le projecteur existe encore en base ? " + (projApres != null));

        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            e.printStackTrace();
        } finally {
            em.close();
        }
    }
}
