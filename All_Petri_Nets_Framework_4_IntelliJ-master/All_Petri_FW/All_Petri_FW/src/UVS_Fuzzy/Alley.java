package UVS_Fuzzy;

import Components.Activation;
import Components.Condition;
import Components.GuardMapping;
import Components.PetriNet;
import Components.PetriNetWindow;
import Components.PetriTransition;
import DataObjects.DataFuzzy;
import DataObjects.DataTransfer;
import DataOnly.TransferOperation;
import Enumerations.TransitionCondition;
import Enumerations.TransitionOperation;

public class Alley {
    public static void main(String[] args) {
        PetriNet pn = new PetriNet();
        pn.PetriNetName = "Alley ST";
        pn.NetworkPort = 1087;

        // P_i - input de la telecomanda (InputFuzzy)
        DataFuzzy pi = new DataFuzzy();
        pi.SetName("P_i");
        pn.PlaceList.add(pi);

        // P_out - Transfer catre Lane 2 in locatia P_st
        DataTransfer pout = new DataTransfer();
        pout.SetName("P_out");
        pout.Value = new TransferOperation("localhost", "1082", "P_st");
        pn.PlaceList.add(pout);

        // Tranzitia t_send
        PetriTransition tsend = new PetriTransition(pn);
        tsend.TransitionName = "t_send";
        tsend.InputPlaceName.add("P_i");

        Condition c1 = new Condition(tsend, "P_i", TransitionCondition.NotNull);
        GuardMapping grd = new GuardMapping();
        grd.condition = c1;
        grd.Activations.add(new Activation(tsend, "P_i", TransitionOperation.SendOverNetwork, "P_out"));

        tsend.GuardMappingList.add(grd);
        tsend.Delay = 0;
        pn.Transitions.add(tsend);

        System.out.println("Alley ST started \n ------------------------------");
        pn.Delay = 2000;

        PetriNetWindow frame = new PetriNetWindow(false);
        frame.petriNet = pn;
        frame.setVisible(true);
    }
}