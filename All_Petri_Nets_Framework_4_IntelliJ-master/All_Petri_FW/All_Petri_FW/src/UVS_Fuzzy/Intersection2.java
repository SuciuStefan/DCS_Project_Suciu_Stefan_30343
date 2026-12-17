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

public class Intersection2 {

    private static ArrayList<PlaceNameWithWeight> weighted(String... places) {
        ArrayList<PlaceNameWithWeight> list = new ArrayList<>();
        for (String place : places) {
            list.add(new PlaceNameWithWeight(place, 1F));
        }
        return list;
    }

    private static ArrayList<String> names(String place) {
        ArrayList<String> list = new ArrayList<>();
        list.add(place);
        return list;
    }

    private static void addSumTransition(PetriNet pn, String name, String a, String b, String out, FLRS flrsPlus) {
        PetriTransition t = new PetriTransition(pn);
        t.TransitionName = name;
        t.InputPlaceName.add(a);
        t.InputPlaceName.add(b);

        Condition c1 = new Condition(t, a, TransitionCondition.NotNull);
        Condition c2 = new Condition(t, b, TransitionCondition.NotNull);
        c1.SetNextCondition(LogicConnector.AND, c2);

        GuardMapping grd = new GuardMapping();
        grd.condition = c1;
        grd.Activations.add(new Activation(t, flrsPlus, weighted(a, b), TransitionOperation.FLRS, names(out)));
        t.GuardMappingList.add(grd);
        t.Delay = 0;
        pn.Transitions.add(t);
    }

    public static void main(String[] args) {
        PetriNet pn = new PetriNet();
        pn.PetriNetName = "Intersection 2 (Pin 2)";
        pn.NetworkPort = 1090;

        DataFuzzy pi1 = new DataFuzzy(); pi1.SetName("P_I1"); pn.PlaceList.add(pi1);
        DataFuzzy pi2 = new DataFuzzy(); pi2.SetName("P_I2"); pn.PlaceList.add(pi2);
        DataFuzzy pi3 = new DataFuzzy(); pi3.SetName("P_I3"); pn.PlaceList.add(pi3);

        DataFuzzy psum1 = new DataFuzzy(); psum1.SetName("P_sum1"); pn.PlaceList.add(psum1);
        DataFuzzy pi = new DataFuzzy(); pi.SetName("P_I"); pn.PlaceList.add(pi);

        for (int i = 1; i <= 3; i++) {
            DataFuzzy po = new DataFuzzy();
            po.SetName("P_o" + i);
            pn.PlaceList.add(po);

            DataTransfer pOut = new DataTransfer();
            pOut.SetName("P_out" + i);
            pOut.Value = new TransferOperation("localhost", "109" + i, "P_o" + i);
            pn.PlaceList.add(pOut);
        }

        String[] constNames = { "c033a", "c033b", "c034" };
        float[] constValues = { 0.33F, 0.33F, 0.34F };
        for (int i = 0; i < 3; i++) {
            DataFuzzy c = new DataFuzzy();
            c.SetName(constNames[i]);
            c.SetValue(new Fuzzy(constValues[i]));
            pn.ConstantPlaceList.add(c);
        }

        FLRS flrsPlus = new FLRS(
                new FV(FZ.NL, FZ.NL, FZ.NL, FZ.NM, FZ.ZR),
                new FV(FZ.NL, FZ.NL, FZ.NM, FZ.ZR, FZ.PM),
                new FV(FZ.NL, FZ.NM, FZ.ZR, FZ.PM, FZ.PL),
                new FV(FZ.NM, FZ.ZR, FZ.PM, FZ.PL, FZ.PL),
                new FV(FZ.ZR, FZ.PM, FZ.PL, FZ.PL, FZ.PL));

        addSumTransition(pn, "t1", "P_I1", "P_I2", "P_sum1", flrsPlus);
        addSumTransition(pn, "t2", "P_sum1", "P_I3", "P_I", flrsPlus);

        // Split P_I -> P_o1, P_o2, P_o3
        PetriTransition ts = new PetriTransition(pn);
        ts.TransitionName = "t_s";
        ts.InputPlaceName.add("P_I");
        GuardMapping grdTs = new GuardMapping();
        grdTs.condition = new Condition(ts, "P_I", TransitionCondition.NotNull);
        for (int i = 0; i < 3; i++) {
            grdTs.Activations.add(new Activation(weighted("P_I", constNames[i]), TransitionOperation.Prod_Fuzzy, "P_o" + (i + 1), ts));
        }
        ts.GuardMappingList.add(grdTs);
        ts.Delay = 0;
        pn.Transitions.add(ts);

        for (int i = 1; i <= 3; i++) {
            PetriTransition tout = new PetriTransition(pn);
            tout.TransitionName = "t_out" + i;
            tout.InputPlaceName.add("P_o" + i);
            GuardMapping grd = new GuardMapping();
            grd.condition = new Condition(tout, "P_o" + i, TransitionCondition.NotNull);
            grd.Activations.add(new Activation(tout, "P_o" + i, TransitionOperation.SendOverNetwork, "P_out" + i));
            tout.GuardMappingList.add(grd);
            tout.Delay = 0;
            pn.Transitions.add(tout);
        }

        System.out.println("Intersection 2 started \n ------------------------------");
        pn.Delay = 2000;
        PetriNetWindow frame = new PetriNetWindow(false);
        frame.petriNet = pn;
        frame.setVisible(true);
    }
}
