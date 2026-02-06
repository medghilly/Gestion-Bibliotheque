package model;

import exception.ValidationException;

public abstract class Entite {
        protected String identifiant;

        public Entite(String identifiant) {
            this.identifiant = identifiant;
        }

        public String getIdentifiant() {
            return identifiant;
        }

        public abstract String getDetails();


    public abstract void valider() throws ValidationException;
}

