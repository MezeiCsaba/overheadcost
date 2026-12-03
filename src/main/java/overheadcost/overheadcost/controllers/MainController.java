package overheadcost.overheadcost.controllers;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import overheadcost.overheadcost.entities.Electricity;
import overheadcost.overheadcost.entities.GasModel;
import overheadcost.overheadcost.entities.LastElectricityRead;
import overheadcost.overheadcost.entities.LastGasModel;
import overheadcost.overheadcost.services.CommonService;
import overheadcost.overheadcost.services.ElectricityService;
import overheadcost.overheadcost.services.GasService;
import overheadcost.overheadcost.services.LastElectricityReadService;
import overheadcost.overheadcost.services.LastGasReadService;

@Controller
public class MainController {

    private ElectricityService electricityService;
    private LastElectricityReadService lastElectricityReadService;
    private GasService gasService;
    private LastGasReadService lastGasReadService;

    @Autowired
    public void setGasReadService(LastGasReadService lastGasReadService) {
        this.lastGasReadService = lastGasReadService;
    }

    @Autowired
    public void setGasService(GasService gasService) {
        this.gasService = gasService;
    }

    @Autowired
    public void setLastElectricityReadService(LastElectricityReadService lastElectricityReadService) {
        this.lastElectricityReadService = lastElectricityReadService;
    }

    @Autowired
    public void setElectricityService(ElectricityService electricityService) {
        this.electricityService = electricityService;
    }

    @RequestMapping("/")
    public String index(Model model) {
        setModel(model, false);
        return "index";
    }

    @RequestMapping("/info")
    public String info(Model model) {
        setModel(model, true);
        return "info";
    }

    @RequestMapping("/addnewelecdata")
    public String dashboard(Model model) {
        setModel(model, false);
        return "addnewelecdata";
    }

    @PostMapping("/addNewElectricityData")
    public String addNewElectricityData(@ModelAttribute Electricity newElectricity, Model model) {
        List<LocalDate> localDateList = electricityService.getAllLocalDateFrom();
        boolean isExists = CommonService.containsSameMonthYear(localDateList, newElectricity.getDate());

        if (!isExists) {
            var lastElectricityRead = lastElectricityReadService.getLastLastElectricityRead();
            var lastElectricity = electricityService.getLastElectricity(LocalDate.now());
            var difference = lastElectricityRead != null
                    ? newElectricity.getT280() - newElectricity.getT180() + lastElectricityRead.getT180() - lastElectricityRead.getT280()
                    : lastElectricity != null ? newElectricity.getT280() - newElectricity.getT180() + lastElectricity.getT180() - lastElectricity.getT280()
                    : 0;
            newElectricity.setDifference(difference);
            electricityService.save(newElectricity);
        }

        setModel(model, false);
        return "index";
    }

    @PostMapping("/addNewLastElectricityData")
    public String addNewLastElectricityData(@ModelAttribute LastElectricityRead newLastElectricity, Model model) {
        List<LocalDate> localDateList = lastElectricityReadService.getAllLocalDateFrom();
        boolean isExists = CommonService.containsSameMonthYear(localDateList, newLastElectricity.getDate());

        if (!isExists) {
            lastElectricityReadService.save(newLastElectricity);
        }

        setModel(model, false);
        return "index";
    }

    @RequestMapping("/addnewgas")
    public String addNewGas(@ModelAttribute GasModel newGas, Model model) {
        setModel(model, false);
        return "addnewgasdata";
    }

    @PostMapping("/addnewgasdata")
    public String addNewGasData(@ModelAttribute GasModel newGas, Model model) {
        List<LocalDate> localDateList = gasService.getAllLocalDateFrom();
        boolean isExistsDate = CommonService.containsSameMonthYear(localDateList, newGas.getDate());

        if (!isExistsDate) {
            gasService.save(newGas);
        }
        setModel(model, false);
        return "index";
    }

    @PostMapping("/addnewlastgasdata")
    public String addNewLastGasData(@ModelAttribute LastGasModel newLastGas, Model model) {
        List<LocalDate> localDateList = lastGasReadService.getAllLocalDateFrom();
        boolean isExists = CommonService.containsSameMonthYear(localDateList, newLastGas.getDate());

        if (!isExists) {
            lastGasReadService.save(newLastGas);
        }

        setModel(model, false);
        return "index";
    }

    @RequestMapping("/rawdata")
    public String rawData(Model model) {
        model.addAttribute("elecDataList", electricityService.findAll());
        model.addAttribute("electricityLastReadList", lastElectricityReadService.getAllLastElectricityRead());
        model.addAttribute("gasDataList", gasService.findAll());
        model.addAttribute("gasDataLastReadList", gasService.getLastGasReadsList());

        setModel(model, false);
        return "rawdata";
    }

    @RequestMapping("/yearlydata")
    public String yearlyData(Model model) {
        model.addAttribute("yearlyData", electricityService.getLast12MonthsData());
        setModel(model, false);
        return "yearlydata";
    }

    private void setModel(Model model, boolean isInfo) {
        var lastElectricity = electricityService.getLastElectricity(LocalDate.now());
        var lastElectricityRead = lastElectricityReadService.getLastLastElectricityRead();
        var lastGas = gasService.getLastGas(LocalDate.now());
        var lastGasRead = lastGasReadService.getLastGas(LocalDate.now());
        model.addAttribute("elecOverHead", lastElectricity == null ? 0 : lastElectricity.getDifference());
        model.addAttribute("elecPercentage", electricityService.getSellPercentage());
        model.addAttribute("lastElectricityRead", lastElectricityRead == null ? new LastElectricityRead() : lastElectricityRead);
        model.addAttribute("lastElectricity", lastElectricity == null ? new Electricity() : lastElectricity);
        model.addAttribute("newElectricity", new Electricity());
        model.addAttribute("newLastElectricity", new LastElectricityRead());
        model.addAttribute("gasOverHead", FloatToInt(gasService.getGasConsumptionLastYear()));
        model.addAttribute("gasDifChartDataList", gasService.getGasDifferenceChartData());
        model.addAttribute("lastGasRead", lastGasRead == null ? 0 : lastGasRead.getGas());
        model.addAttribute("lastGas", lastGas == null ? 0 : lastGas.getConsumption());
        model.addAttribute("newGas", new GasModel());
        model.addAttribute("newLastGas", new LastGasModel());
        model.addAttribute("gasChartDataList", gasService.getGasChartData(isInfo));
        model.addAttribute("chartDataList", electricityService.getChartData(isInfo));
    }

    private int[] FloatToInt(float[] floatArray) {
        int[] intArray = new int[floatArray.length];
        for (int i = 0; i < floatArray.length; i++) {
            intArray[i] = (int) floatArray[i]; // Explicit típuskonverzió
        }
        return intArray;
    }
}
