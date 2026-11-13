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

/**
 * Intersection model, port 1080.
 *
 * P_I1,P_I2 --t1--> P_sum1 \
 *                            --t3--> P_I --t_s (split)--> P_o1..P_o4 --t_out1..4--> P_out1..4
 * P_I3,P_I4 --t2--> P_sum2 /                                                     (catre Lane1..4)
 */
public class Intersection {

    // Lista de locatii cu pondere 1 (formatul cerut de FLRS / Prod_Fuzzy)
    private static ArrayList<PlaceNameWithWeight> weighted(String... places) {
        ArrayList<PlaceNameWithWeight> list = new ArrayList<>();
        for (String place : places) {
            list.add(new PlaceNameWithWeight(place, 1F));
        }
        return list;
    }

    // Lista de nume de locatii (formatul cerut pentru iesirea FLRS)
    private static ArrayList<String> names(String place) {
        ArrayList<String> list = new ArrayList<>();
        list.add(place);
        return list;
    }

    /**
     * Tranzitie de adunare a doua locatii (a, b) -> out, cu 3 cazuri (guards):
     *  1) ambele au token  -> FLRS + (tabelul 5x5)
     *  2) doar a are token -> Move a -> out  (cealalta banda are rosu)
     *  3) doar b are token -> Move b -> out
     * Ordinea conteaza: framework-ul foloseste primul guard adevarat.
     */
    private static PetriTransition addTransition(PetriNet pn, String name, String a, String b,
            String out, FLRS flrsPlus) {

        PetriTransition t = new PetriTransition(pn);
        t.TransitionName = name;
        t.InputPlaceName.add(a);
        t.InputPlaceName.add(b);

        // Guard 1: a si b au token -> FLRS +
        Condition both1 = new Condition(t, a, TransitionCondition.NotNull);
        Condition both2 = new Condition(t, b, TransitionCondition.NotNull);
        both1.SetNextCondition(LogicConnector.AND, both2);
        GuardMapping grdBoth = new GuardMapping();
        grdBoth.condition = both1;
        grdBoth.Activations.add(new Activation(t, flrsPlus, weighted(a, b),
                TransitionOperation.FLRS, names(out)));
        t.GuardMappingList.add(grdBoth);

//        // Guard 2: doar a
//        Condition onlyA1 = new Condition(t, a, TransitionCondition.NotNull);
//        Condition onlyA2 = new Condition(t, b, TransitionCondition.IsNull);
//        onlyA1.SetNextCondition(LogicConnector.AND, onlyA2);
//        GuardMapping grdA = new GuardMapping();
//        grdA.condition = onlyA1;
//        grdA.Activations.add(new Activation(t, a, TransitionOperation.Move, out));
//        t.GuardMappingList.add(grdA);
//
//        // Guard 3: doar b
//        Condition onlyB1 = new Condition(t, a, TransitionCondition.IsNull);
//        Condition onlyB2 = new Condition(t, b, TransitionCondition.NotNull);
//        onlyB1.SetNextCondition(LogicConnector.AND, onlyB2);
//        GuardMapping grdB = new GuardMapping();
//        grdB.condition = onlyB1;
//        grdB.Activations.add(new Activation(t, b, TransitionOperation.Move, out));
//        t.GuardMappingList.add(grdB);

        t.Delay = 0;
        pn.Transitions.add(t);
        return t;
    }

    private static DataFuzzy fuzzyPlace(PetriNet pn, String name) {
        DataFuzzy p = new DataFuzzy();
        p.SetName(name);
        pn.PlaceList.add(p);
        return p;
    }

    // Construieste reteaua; separat de main ca sa poata fi testata fara fereastra
    public static PetriNet buildNet() {

        PetriNet pn = new PetriNet();
        pn.PetriNetName = "Intersection";
        pn.NetworkPort = 1080;

        //  Locatii de intrare (primite de la Lane1..4)
        fuzzyPlace(pn, "P_I1");
        fuzzyPlace(pn, "P_I2");
        fuzzyPlace(pn, "P_I3");
        fuzzyPlace(pn, "P_I4");

        // Sume intermediare si locatia centrala P_I
        fuzzyPlace(pn, "P_sum1");
        fuzzyPlace(pn, "P_sum2");
        fuzzyPlace(pn, "P_I");

        //  Locatii de iesire (dupa split)
        for (int i = 1; i <= 4; i++) {
            fuzzyPlace(pn, "P_o" + i);
        }

        // P_out1..4 : DataTransfer catre Lane i (port 108i), locatia P_o<i> din Lane i
        for (int i = 1; i <= 4; i++) {
            DataTransfer pOut = new DataTransfer();
            pOut.SetName("P_out" + i);
            pOut.Value = new TransferOperation("localhost", "108" + i, "P_o" + i);
            pn.PlaceList.add(pOut);
        }

        //  Constantele de split (in ConstantPlaceList)
        // 0.25 + 0.50 + 0.13 + 0.12 = 1  (whiteboard: Total = 1)
        String[] constNames = { "c025", "c050", "c013", "c012" };
        float[] constValues = { 0.25F, 0.50F, 0.13F, 0.12F };
        for (int i = 0; i < 4; i++) {
            DataFuzzy c = new DataFuzzy();
            c.SetName(constNames[i]);
            c.SetValue(new Fuzzy(constValues[i]));
            c.Printable = false;
            pn.ConstantPlaceList.add(c);
        }

        // FLRS + (tabel 5x5, x1 = linii, x2 = coloane)
        //          x2:  NL  NM  ZR  PM  PL
        FLRS flrsPlus = new FLRS(
            new FV(FZ.NL), new FV(FZ.NL), new FV(FZ.NL), new FV(FZ.NM), new FV(FZ.ZR),
            new FV(FZ.NL), new FV(FZ.NL), new FV(FZ.NM), new FV(FZ.ZR), new FV(FZ.PM),
            new FV(FZ.NL), new FV(FZ.NM), new FV(FZ.ZR), new FV(FZ.PM), new FV(FZ.PL),
            new FV(FZ.NM), new FV(FZ.ZR), new FV(FZ.PM), new FV(FZ.PL), new FV(FZ.PL),
            new FV(FZ.ZR), new FV(FZ.PM), new FV(FZ.PL), new FV(FZ.PL), new FV(FZ.PL));
        flrsPlus.Print();

        // Tranzitii de adunare
        addTransition(pn, "t1", "P_I1", "P_I2", "P_sum1", flrsPlus);
        addTransition(pn, "t2", "P_I3", "P_I4", "P_sum2", flrsPlus);
        addTransition(pn, "t3", "P_sum1", "P_sum2", "P_I", flrsPlus);

        // t_s : split cu Prod_Fuzzy
        // P_o1 = P_I * 0.25, P_o2 = P_I * 0.50, P_o3 = P_I * 0.13, P_o4 = P_I * 0.12
        PetriTransition ts = new PetriTransition(pn);
        ts.TransitionName = "t_s";
        ts.InputPlaceName.add("P_I");

        Condition tsCt1 = new Condition(ts, "P_I", TransitionCondition.NotNull);
        GuardMapping grdTs = new GuardMapping();
        grdTs.condition = tsCt1;
        for (int i = 0; i < 4; i++) {
            // P_I si constanta (gasita automat in ConstantPlaceList) se inmultesc
            grdTs.Activations.add(new Activation(weighted("P_I", constNames[i]),
                    TransitionOperation.Prod_Fuzzy, "P_o" + (i + 1), ts));
        }
        ts.GuardMappingList.add(grdTs);
        ts.Delay = 0;
        pn.Transitions.add(ts);

        // t_out1..4 : P_o<i> -> P_out<i> (prin retea)
        for (int i = 1; i <= 4; i++) {
            PetriTransition tout = new PetriTransition(pn);
            tout.TransitionName = "t_out" + i;
            tout.InputPlaceName.add("P_o" + i);

            Condition ct = new Condition(tout, "P_o" + i, TransitionCondition.NotNull);
            GuardMapping grd = new GuardMapping();
            grd.condition = ct;
            grd.Activations.add(new Activation(tout, "P_o" + i,
                    TransitionOperation.SendOverNetwork, "P_out" + i));
            tout.GuardMappingList.add(grd);
            tout.Delay = 0;
            pn.Transitions.add(tout);
        }

        return pn;
    }

    public static void main(String[] args) {
        PetriNet pn = buildNet();
        System.out.println("Intersection started \n ------------------------------");
        pn.Delay = 2000;

        PetriNetWindow frame = new PetriNetWindow(false);
        frame.petriNet = pn;
        frame.setVisible(true);
    }
}
