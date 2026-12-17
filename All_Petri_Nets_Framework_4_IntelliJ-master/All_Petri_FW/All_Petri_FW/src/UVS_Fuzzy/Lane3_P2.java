package UVS_Fuzzy;

import java.util.ArrayList;
import Components.Activation;
import Components.Condition;
import Components.GuardMapping;
import Components.PetriNet;
import Components.PetriNetWindow;
import Components.PetriTransition;
import DataObjects.DataFuzzy;
import DataObjects.DataTransfer;
import DataOnly.FLRS;
import DataOnly.FV;
import DataOnly.Fuzzy;
import DataOnly.PlaceNameWithWeight;
import DataOnly.TransferOperation;
import Enumerations.FZ;
import Enumerations.LogicConnector;
import Enumerations.TransitionCondition;
import Enumerations.TransitionOperation;

public class Lane3_P2 {
    static final int LANE = 3;

    private static ArrayList<PlaceNameWithWeight> weighted(String place) {
        ArrayList<PlaceNameWithWeight> list = new ArrayList<>();
        list.add(new PlaceNameWithWeight(place, 1F));
        return list;
    }

    private static ArrayList<String> names(String place) {
        ArrayList<String> list = new ArrayList<>();
        list.add(place);
        return list;
    }

    public static void main(String[] args) {
        PetriNet pn = new PetriNet();
        pn.PetriNetName = "Pin2 Lane " + LANE + " (West)";
        pn.NetworkPort = 1090 + LANE;

        DataFuzzy green = new DataFuzzy(); green.SetName("green"); green.SetValue(new Fuzzy(0.0F));
        pn.ConstantPlaceList.add(green);

        DataFuzzy p_i = new DataFuzzy(); p_i.SetName("P_i"); pn.PlaceList.add(p_i);
        DataFuzzy p_l = new DataFuzzy(); p_l.SetName("P_l"); pn.PlaceList.add(p_l);
        DataFuzzy p_tl = new DataFuzzy(); p_tl.SetName("P_TL"); pn.PlaceList.add(p_tl);
        DataFuzzy p_o = new DataFuzzy(); p_o.SetName("P_o"); pn.PlaceList.add(p_o);

        DataTransfer p_out = new DataTransfer(); p_out.SetName("P_out");
        p_out.Value = new TransferOperation("localhost", "1090", "P_I" + LANE);
        pn.PlaceList.add(p_out);

        DataFuzzy p_o_exit = new DataFuzzy(); p_o_exit.SetName("P_o" + LANE); pn.PlaceList.add(p_o_exit);

        // Trimite traficul inapoi spre Pin 1 (Lane2, locatia P_R)
        DataTransfer p_exit = new DataTransfer(); p_exit.SetName("P_Exit" + LANE);
        p_exit.Value = new TransferOperation("localhost", "1082", "P_R");
        pn.PlaceList.add(p_exit);

        FLRS flrsMove = new FLRS(new FV(FZ.NL), new FV(FZ.NM), new FV(FZ.ZR), new FV(FZ.PM), new FV(FZ.PL));

        PetriTransition t_in = new PetriTransition(pn); t_in.TransitionName = "t_in"; t_in.InputPlaceName.add("P_i");
        GuardMapping grdtin = new GuardMapping(); grdtin.condition = new Condition(t_in, "P_i", TransitionCondition.NotNull);
        grdtin.Activations.add(new Activation(t_in, flrsMove, weighted("P_i"), TransitionOperation.FLRS, names("P_l")));
        t_in.GuardMappingList.add(grdtin); t_in.Delay = 0; pn.Transitions.add(t_in);

        PetriTransition t_out = new PetriTransition(pn); t_out.TransitionName = "t_out";
        t_out.InputPlaceName.add("P_l"); t_out.InputPlaceName.add("P_TL");
        Condition toutCt1 = new Condition(t_out, "P_l", TransitionCondition.NotNull);
        Condition toutCt2 = new Condition(t_out, "P_TL", TransitionCondition.Equal, "green");
        toutCt1.SetNextCondition(LogicConnector.AND, toutCt2);
        GuardMapping grdtout = new GuardMapping(); grdtout.condition = toutCt1;
        grdtout.Activations.add(new Activation(t_out, flrsMove, weighted("P_l"), TransitionOperation.FLRS, names("P_o")));
        grdtout.Activations.add(new Activation(t_out, "P_TL", TransitionOperation.Move, "P_TL"));
        t_out.GuardMappingList.add(grdtout); t_out.Delay = 1; pn.Transitions.add(t_out);

        PetriTransition t_send2 = new PetriTransition(pn); t_send2.TransitionName = "t_send2"; t_send2.InputPlaceName.add("P_o");
        GuardMapping grdtsend = new GuardMapping(); grdtsend.condition = new Condition(t_send2, "P_o", TransitionCondition.NotNull);
        grdtsend.Activations.add(new Activation(t_send2, "P_o", TransitionOperation.SendOverNetwork, "P_out"));
        t_send2.GuardMappingList.add(grdtsend); t_send2.Delay = 0; pn.Transitions.add(t_send2);

        PetriTransition t_exit = new PetriTransition(pn); t_exit.TransitionName = "t_1"; t_exit.InputPlaceName.add("P_o" + LANE);
        GuardMapping grdtexit = new GuardMapping(); grdtexit.condition = new Condition(t_exit, "P_o" + LANE, TransitionCondition.NotNull);
        grdtexit.Activations.add(new Activation(t_exit, "P_o" + LANE, TransitionOperation.SendOverNetwork, "P_Exit" + LANE));
        t_exit.GuardMappingList.add(grdtexit); t_exit.Delay = 0; pn.Transitions.add(t_exit);

        System.out.println("Pin2 Lane " + LANE + " started \n ------------------------------");
        pn.Delay = 2000;
        PetriNetWindow frame = new PetriNetWindow(false); frame.petriNet = pn; frame.setVisible(true);
    }
}
