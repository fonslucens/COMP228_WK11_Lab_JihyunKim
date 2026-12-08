module W11_Lab_ATM_Banking_Simulator {
	requires javafx.controls;
	requires java.sql;

	opens campusbank.atm to javafx.graphics;
	opens campusbank.atm.model to javafx.base;
}
