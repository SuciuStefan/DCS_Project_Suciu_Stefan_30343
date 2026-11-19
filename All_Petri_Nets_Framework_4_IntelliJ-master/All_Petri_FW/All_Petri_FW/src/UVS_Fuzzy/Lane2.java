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

public class Lane2 {
    static final int LANE = 2;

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

    public static PetriNet buildNet() {
        PetriNet pn = new PetriNet();
        pn.PetriNetName = "Lane " + LANE;
        pn.NetworkPort = 1080 + LANE;

        // P_R si P_st primesc trafic de pe retea de la Giratoriu respectiv Alee
        DataFuzzy p_r = new DataFuzzy(); p_r.SetName("P_R"); pn.PlaceList.add(p_r);
        DataFuzzy p_st = new DataFuzzy(); p_st.SetName("P_st"); pn.PlaceList.add(p_st);

        DataFuzzy p_l = new DataFuzzy(); p_l.SetName("P_l"); pn.PlaceList.add(p_l);

        // P_TL ramane DataFuzzy la intentia profei (datorita override-ului la equals)
        DataFuzzy p_tl = new DataFuzzy(); p_tl.SetName("P_TL"); pn.PlaceList.add(p_tl);
        DataFuzzy p_o = new DataFuzzy(); p_o.SetName("P_o"); pn.PlaceList.add(p_o);

        DataTransfer p_out = new DataTransfer(); p_out.SetName("P_out");
        p_out.Value = new TransferOperation("localhost", "1080", "P_I" + LANE); pn.PlaceList.add(p_out);

        DataFuzzy p_o_exit = new DataFuzzy(); p_o_exit.SetName("P_o" + LANE); pn.PlaceList.add(p_o_exit);

        // Exit Lane 2 a devenit DataTransfer spre Giratoriu!
        DataTransfer p_exit = new DataTransfer(); p_exit.SetName("P_Exit" + LANE);
        p_exit.Value = new TransferOperation("localhost", "1086", "P_i1"); pn.PlaceList.add(p_exit);

        DataFuzzy green = new DataFuzzy(); green.SetName("green");
        green.SetValue(new Fuzzy(0.0F)); green.Printable = false; pn.ConstantPlaceList.add(green);

        FLRS flrsMove = new FLRS(new FV(FZ.NL), new FV(FZ.NM), new FV(FZ.ZR), new FV(FZ.PM), new FV(FZ.PL));
        FLRS flrsPlus = new FLRS(
                new FV(FZ.NL, FZ.NL, FZ.NL, FZ.NM, FZ.ZR),
                new FV(FZ.NL, FZ.NL, FZ.NM, FZ.ZR, FZ.PM),
                new FV(FZ.NL, FZ.NM, FZ.ZR, FZ.PM, FZ.PL),
                new FV(FZ.NM, FZ.ZR, FZ.PM, FZ.PL, FZ.PL),
                new FV(FZ.ZR, FZ.PM, FZ.PL, FZ.PL, FZ.PL)
        );

        // t_in : P_R + P_st -> P_l
        PetriTransition t_in = new PetriTransition(pn); t_in.TransitionName = "t_in";
        t_in.InputPlaceName.add("P_R"); t_in.InputPlaceName.add("P_st");
        Condition c1 = new Condition(t_in, "P_R", TransitionCondition.NotNull);
        Condition c2 = new Condition(t_in, "P_st", TransitionCondition.NotNull);
        c1.SetNextCondition(LogicConnector.AND, c2);
        GuardMapping grdtin = new GuardMapping(); grdtin.condition = c1;
        ArrayList<PlaceNameWithWeight> inTin = new ArrayList<>();
        inTin.add(new PlaceNameWithWeight("P_R", 1F));
        inTin.add(new PlaceNameWithWeight("P_st", 1F));
        ArrayList<String> outTin = new ArrayList<>(); outTin.add("P_l");
        grdtin.Activations.add(new Activation(t_in, flrsPlus, inTin, TransitionOperation.FLRS, outTin));

        t_in.GuardMappingList.add(grdtin); pn.Transitions.add(t_in);
        // t_out
        PetriTransition t_out = new PetriTransition(pn); t_out.TransitionName = "t_out";
        t_out.InputPlaceName.add("P_l"); t_out.InputPlaceName.add("P_TL");
        Condition toutCt1 = new Condition(t_out, "P_l", TransitionCondition.NotNull);
        Condition toutCt2 = new Condition(t_out, "P_TL", TransitionCondition.Equal, "green");
        toutCt1.SetNextCondition(LogicConnector.AND, toutCt2);
        GuardMapping grdtout = new GuardMapping(); grdtout.condition = toutCt1;
        grdtout.Activations.add(new Activation(t_out, flrsMove, weighted("P_l"), TransitionOperation.FLRS, names("P_o")));
        grdtout.Activations.add(new Activation(t_out, "P_TL", TransitionOperation.Move, "P_TL"));
        t_out.GuardMappingList.add(grdtout); t_out.Delay = 1; pn.Transitions.add(t_out);

        // t_send2
        PetriTransition t_send2 = new PetriTransition(pn); t_send2.TransitionName = "t_send2"; t_send2.InputPlaceName.add("P_o");
        GuardMapping grdtsend = new GuardMapping(); grdtsend.condition = new Condition(t_send2, "P_o", TransitionCondition.NotNull);
        grdtsend.Activations.add(new Activation(t_send2, "P_o", TransitionOperation.SendOverNetwork, "P_out"));
        t_send2.GuardMappingList.add(grdtsend); pn.Transitions.add(t_send2);

        // t_1 (Iesirea spre Giratoriu)
        PetriTransition t_exit = new PetriTransition(pn); t_exit.TransitionName = "t_1"; t_exit.InputPlaceName.add("P_o" + LANE);
        GuardMapping grdtexit = new GuardMapping(); grdtexit.condition = new Condition(t_exit, "P_o" + LANE, TransitionCondition.NotNull);
        grdtexit.Activations.add(new Activation(t_exit, "P_o" + LANE, TransitionOperation.SendOverNetwork, "P_Exit" + LANE)); // Send Over Network!
        t_exit.GuardMappingList.add(grdtexit); pn.Transitions.add(t_exit);

        return pn;
    }

    public static void main(String[] args) {
        PetriNet pn = buildNet();
        System.out.println("Lane " + LANE + " started \n ------------------------------");
        pn.Delay = 2000;
        PetriNetWindow frame = new PetriNetWindow(false); frame.petriNet = pn; frame.setVisible(true);
    }
}