package UVS_Fuzzy;

import java.util.ArrayList;
import Components.Activation;
import Components.Condition;
import Components.GuardMapping;
import Components.PetriNet;
import Components.PetriNetWindow;
import Components.PetriTransition;
import DataObjects.DataFuzzy;
import DataOnly.FLRS;
import DataOnly.FV;
import DataOnly.PlaceNameWithWeight;
import Enumerations.FZ;
import Enumerations.TransitionCondition;
import Enumerations.TransitionOperation;

public class AlleyOut {
    public static void main(String[] args) {
        PetriNet pn = new PetriNet();
        pn.PetriNetName = "Alley Out";
        pn.NetworkPort = 1089;

        DataFuzzy pi = new DataFuzzy(); pi.SetName("P_i"); pn.PlaceList.add(pi);
        DataFuzzy pout = new DataFuzzy(); pout.SetName("P_out"); pn.PlaceList.add(pout);

        FLRS flrsMove = new FLRS(new FV(FZ.NL), new FV(FZ.NM), new FV(FZ.ZR), new FV(FZ.PM), new FV(FZ.PL));

        ArrayList<PlaceNameWithWeight> in = new ArrayList<>();
        in.add(new PlaceNameWithWeight("P_i", 1F));
        ArrayList<String> out = new ArrayList<>();
        out.add("P_out");

        PetriTransition t1 = new PetriTransition(pn);
        t1.TransitionName = "t_1";
        t1.InputPlaceName.add("P_i");
        GuardMapping grd = new GuardMapping();
        grd.condition = new Condition(t1, "P_i", TransitionCondition.NotNull);
        grd.Activations.add(new Activation(t1, flrsMove, in, TransitionOperation.FLRS, out));
        t1.GuardMappingList.add(grd);
        t1.Delay = 0;
        pn.Transitions.add(t1);

        System.out.println("Alley Out started \n ------------------------------");
        pn.Delay = 2000;
        PetriNetWindow frame = new PetriNetWindow(false);
        frame.petriNet = pn;
        frame.setVisible(true);
    }
}
