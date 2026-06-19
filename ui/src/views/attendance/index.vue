<script setup>
import { nextTick, onBeforeUnmount, onMounted, ref, watch } from "vue";
import { useRoute } from "vue-router";
import { ElMessage, ElNotification } from "element-plus";
import {
  Calendar,
  Download,
  EditPen,
  Histogram,
  Aim,
  Refresh,
  Search,
  Setting,
} from "@element-plus/icons-vue";
import request from "@/utils/request";
import {
  closeLeaveWebSocket,
  initLeaveWebSocket,
} from "@/utils/leaveWebSocket";
import { exportAttendanceApi } from "@/api/export";
import {
  getAmapRuntimeErrorMessage,
  getAmapMissingConfigMessage,
  getAmapCurrentLocation,
  loadAmap,
  reverseGeocodeByAmap,
} from "@/utils/amap";

const route = useRoute();

const activeTab = ref(route.query.tab || "daily");
const loading = ref(false);
const tableData = ref([]);
const total = ref(0);
const page = ref(1);
const pageSize = ref(10);
const mapInitError = ref("");
const mapSearchKeyword = ref("");
const mapSearchLoading = ref(false);
const mapSearchResults = ref([]);
const currentLocationLoading = ref(false);
const MAX_ADMIN_LOCATION_ACCURACY = 120;

const attendanceConfig = ref({
  workStartTime: "09:00",
  workEndTime: "18:00",
  signMode: "TIME",
  locationName: "",
  locationAddress: "",
  longitude: null,
  latitude: null,
  allowedRadius: 100,
  mapProvider: "AMAP",
});

const searchForm = ref({
  name: "",
  date: new Date().toISOString().slice(0, 10),
  month: new Date().toISOString().slice(0, 7),
});

let amapInstance = null;
let mapInstance = null;
let markerInstance = null;
let circleInstance = null;
let circleHaloInstance = null;
let placeSearchInstance = null;
let geocoderInstance = null;
let autoCompleteInstance = null;
let mapSearchTimer = null;
const DEFAULT_MAP_CENTER = [113.710865, 34.608638];

const getConfiguredMapCenter = () => {
  const longitude = Number(attendanceConfig.value.longitude);
  const latitude = Number(attendanceConfig.value.latitude);
  if (
    Number.isFinite(longitude) &&
    Number.isFinite(latitude) &&
    isCoordinateWithinAmapRange(longitude, latitude)
  ) {
    return [longitude, latitude];
  }
  return DEFAULT_MAP_CENTER;
};

const focusMapToConfig = () => {
  if (!mapInstance) return;
  const center = getConfiguredMapCenter();
  if (typeof mapInstance.resize === "function") {
    mapInstance.resize();
  }
  mapInstance.setZoomAndCenter(17, center);
};

const buildPinIcon = () => {
  const svg = `
    <svg xmlns="http://www.w3.org/2000/svg" width="44" height="54" viewBox="0 0 44 54">
      <ellipse cx="22" cy="48" rx="14" ry="5" fill="#c2410c" opacity=".28"/>
      <path d="M22 2C12.6 2 5 9.6 5 19c0 13.2 17 31 17 31s17-17.8 17-31C39 9.6 31.4 2 22 2z" fill="#f97316"/>
      <path d="M22 2C12.6 2 5 9.6 5 19c0 13.2 17 31 17 31s17-17.8 17-31C39 9.6 31.4 2 22 2z" fill="url(#g)"/>
      <circle cx="22" cy="19" r="8" fill="#fff"/>
      <circle cx="22" cy="19" r="4.5" fill="#fb923c"/>
      <path d="M22 2C12.6 2 5 9.6 5 19c0 13.2 17 31 17 31s17-17.8 17-31C39 9.6 31.4 2 22 2z" fill="none" stroke="#fff" stroke-width="3"/>
      <defs>
        <linearGradient id="g" x1="8" y1="7" x2="36" y2="39" gradientUnits="userSpaceOnUse">
          <stop stop-color="#ef4444"/>
          <stop offset="1" stop-color="#f97316"/>
        </linearGradient>
      </defs>
    </svg>
  `;

  return new amapInstance.Icon({
    size: new amapInstance.Size(44, 54),
    image: `data:image/svg+xml;charset=utf-8,${encodeURIComponent(svg)}`,
    imageSize: new amapInstance.Size(44, 54),
  });
};

const clearMapOverlay = () => {
  if (markerInstance && mapInstance) {
    mapInstance.remove(markerInstance);
  }
  if (circleInstance && mapInstance) {
    mapInstance.remove(circleInstance);
  }
  if (circleHaloInstance && mapInstance) {
    mapInstance.remove(circleHaloInstance);
  }
  markerInstance = null;
  circleInstance = null;
  circleHaloInstance = null;
};

const isCoordinateWithinAmapRange = (longitude, latitude) =>
  Number.isFinite(longitude) &&
  Number.isFinite(latitude) &&
  longitude >= 73 &&
  longitude <= 136 &&
  latitude >= 3 &&
  latitude <= 54;

const syncMapOverlay = () => {
  if (!amapInstance || !mapInstance) return;

  const longitude = Number(attendanceConfig.value.longitude);
  const latitude = Number(attendanceConfig.value.latitude);

  if (Number.isNaN(longitude) || Number.isNaN(latitude)) {
    clearMapOverlay();
    if (typeof mapInstance.resize === "function") {
      mapInstance.resize();
    }
    return;
  }

  if (!isCoordinateWithinAmapRange(longitude, latitude)) {
    clearMapOverlay();
    mapInstance.setCenter(DEFAULT_MAP_CENTER);
    mapInstance.setZoom(15);
    mapInitError.value =
      "当前保存的签到坐标超出高德地图显示范围，请在地图上重新选择签到点。";
    if (typeof mapInstance.resize === "function") {
      mapInstance.resize();
    }
    return;
  }

  mapInitError.value = "";
  const center = [longitude, latitude];
  const centerLngLat = new amapInstance.LngLat(longitude, latitude);

  if (!markerInstance) {
    markerInstance = new amapInstance.Marker({
      position: centerLngLat,
      title: attendanceConfig.value.locationName || "考勤签到点",
      icon: buildPinIcon(),
      anchor: "bottom-center",
      zIndex: 200,
    });
    markerInstance.setMap(mapInstance);
    mapInstance.add(markerInstance);
  } else {
    markerInstance.setPosition(centerLngLat);
    markerInstance.setTitle(
      attendanceConfig.value.locationName || "考勤签到点"
    );
    if (typeof markerInstance.setIcon === "function") {
      markerInstance.setIcon(buildPinIcon());
    }
    markerInstance.setMap(mapInstance);
  }

  const radius = Number(attendanceConfig.value.allowedRadius) || 100;
  if (!circleInstance) {
    circleInstance = new amapInstance.Circle({
      center: centerLngLat,
      radius,
      strokeColor: "#ea580c",
      strokeOpacity: 1,
      strokeWeight: 4,
      strokeStyle: "solid",
      fillColor: "#f97316",
      fillOpacity: 0.24,
      zIndex: 160,
      bubble: false,
    });
    circleInstance.setMap(mapInstance);
    mapInstance.add(circleInstance);
  } else {
    circleInstance.setCenter(centerLngLat);
    circleInstance.setRadius(radius);
    if (typeof circleInstance.show === "function") {
      circleInstance.show();
    }
    circleInstance.setMap(mapInstance);
  }

  if (!circleHaloInstance) {
    circleHaloInstance = new amapInstance.CircleMarker({
      center: centerLngLat,
      radius: 12,
      strokeColor: "#ffffff",
      strokeWeight: 3,
      strokeOpacity: 1,
      fillColor: "#f97316",
      fillOpacity: 0.96,
      zIndex: 190,
      bubble: false,
    });
    circleHaloInstance.setMap(mapInstance);
    mapInstance.add(circleHaloInstance);
  } else {
    circleHaloInstance.setCenter(centerLngLat);
    circleHaloInstance.setMap(mapInstance);
  }

  if (typeof circleInstance.setOptions === "function") {
    circleInstance.setOptions({ zIndex: 160 });
  }
  if (typeof markerInstance.setzIndex === "function") {
    markerInstance.setzIndex(200);
  }

  if (typeof mapInstance.resize === "function") {
    mapInstance.resize();
  }
  if (typeof mapInstance.setFitView === "function") {
    window.setTimeout(() => {
      mapInstance.setFitView(
        [circleInstance, markerInstance],
        false,
        [60, 60, 60, 60],
        17
      );
    }, 60);
  }
};

const resolveLocationAddress = async (lnglat) => {
  try {
    const geocoder = new amapInstance.Geocoder();
    const address = await new Promise((resolve, reject) => {
      geocoder.getAddress([lnglat.lng, lnglat.lat], (status, result) => {
        if (status === "complete" && result.regeocode?.formattedAddress) {
          resolve(result.regeocode.formattedAddress);
          return;
        }
        reject(new Error("AMap geocoder returned empty result"));
      });
    });
    attendanceConfig.value.locationAddress = address || "";
    return;
  } catch (error) {
    try {
      attendanceConfig.value.locationAddress =
        (await reverseGeocodeByAmap(lnglat.lng, lnglat.lat)) || "";
      return;
    } catch (fallbackError) {
      console.error("高德逆地理编码失败", fallbackError);
    }
  }

  attendanceConfig.value.locationAddress = "";
};

const fillLocationByLngLat = async (lnglat) => {
  attendanceConfig.value.longitude = Number(lnglat.lng.toFixed(6));
  attendanceConfig.value.latitude = Number(lnglat.lat.toFixed(6));
  attendanceConfig.value.locationName =
    attendanceConfig.value.locationName || "考勤签到点";
  await resolveLocationAddress(lnglat);
  syncMapOverlay();
  focusMapToConfig();
};

const useCurrentAmapLocation = async () => {
  if (!amapInstance || !mapInstance) {
    await initAttendanceMap();
  }

  currentLocationLoading.value = true;
  try {
    const location = await getAmapCurrentLocation();
    const accuracy = Number(location.accuracy);
    if (!Number.isFinite(accuracy) || accuracy > MAX_ADMIN_LOCATION_ACCURACY) {
      throw new Error(
        `当前浏览器定位精度不足${
          Number.isFinite(accuracy) ? `（约 ${Math.round(accuracy)} 米）` : ""
        }，请在地图上点击准确签到点或搜索精确地址后选择。`
      );
    }
    const lnglat = {
      lng: Number(location.longitude),
      lat: Number(location.latitude),
    };
    attendanceConfig.value.locationName = "当前位置考勤点";
    attendanceConfig.value.locationAddress = location.address || "";
    await fillLocationByLngLat(lnglat);
    if (!attendanceConfig.value.locationAddress) {
      attendanceConfig.value.locationAddress = await reverseGeocodeByAmap(
        lnglat.lng,
        lnglat.lat
      );
    }
    mapSearchKeyword.value =
      attendanceConfig.value.locationAddress ||
      attendanceConfig.value.locationName;
    mapSearchResults.value = [];
    ElMessage.success("已使用当前高德定位设置签到点");
  } catch (error) {
    console.error("获取当前高德定位失败", error);
    syncMapOverlay();
    const message = String(error?.message || "");
    if (
      message.includes("permission denied") ||
      message.includes("PERMISSION_DENIED") ||
      message.includes("Get ipLocation failed")
    ) {
      ElMessage.warning(
        "浏览器定位权限被拒绝，请在地址栏允许定位；也可以直接搜索或点击地图选点。"
      );
      return;
    }
    ElMessage.warning(message || "获取当前位置失败，请直接搜索或点击地图选点");
  } finally {
    currentLocationLoading.value = false;
  }
};

const normalizePoiLocation = (location) => {
  if (!location) return null;
  const lng = Number(location.lng ?? location.longitude);
  const lat = Number(location.lat ?? location.latitude);
  if (!Number.isFinite(lng) || !Number.isFinite(lat)) return null;
  return { lng, lat };
};

const formatPoiAddress = (poi) => {
  const parts = [
    poi.pname,
    poi.cityname,
    poi.adname,
    poi.district,
    poi.address,
  ].filter((item) => item && typeof item === "string");
  return parts.join("") || poi.name || "";
};

const selectMapSearchResult = async (poi) => {
  let location = normalizePoiLocation(poi?.location);
  if (!location && geocoderInstance) {
    const keyword = [poi?.district, poi?.name, poi?.address]
      .filter(Boolean)
      .join("");
    const geocodes = await new Promise((resolve) => {
      geocoderInstance.getLocation(keyword, (status, result) => {
        resolve(status === "complete" ? result?.geocodes || [] : []);
      });
    });
    location = normalizePoiLocation(geocodes[0]?.location);
  }
  if (!location) {
    ElMessage.warning("该搜索结果没有可用坐标，请换一个位置");
    return;
  }

  attendanceConfig.value.locationName = poi.name || "考勤签到点";
  await fillLocationByLngLat(location);
  attendanceConfig.value.locationAddress =
    formatPoiAddress(poi) || attendanceConfig.value.locationAddress;
  mapSearchKeyword.value = poi.name || mapSearchKeyword.value;
  mapSearchResults.value = [];
};

const searchMapLocation = async () => {
  const keyword = mapSearchKeyword.value.trim();
  if (!keyword) {
    ElMessage.warning("请输入要搜索的位置");
    return;
  }

  if (!amapInstance || !mapInstance) {
    await initAttendanceMap();
  }
  if (!amapInstance || !mapInstance) return;

  ensureMapSearchServices();
  if (!placeSearchInstance) {
    placeSearchInstance = new amapInstance.PlaceSearch({
      city: "郑州",
      citylimit: false,
      pageSize: 10,
      extensions: "base",
    });
  }
  mapSearchLoading.value = true;
  try {
    const pois = await new Promise((resolve) => {
      placeSearchInstance.search(keyword, (status, result) => {
        if (status === "complete" && result.poiList?.pois?.length) {
          resolve(result.poiList.pois);
          return;
        }
        geocoderInstance.getLocation(keyword, (geoStatus, geoResult) => {
          const geocodes = geoResult?.geocodes || [];
          resolve(
            geoStatus === "complete"
              ? geocodes.map((item, index) => ({
                  id: `geocode-${index}`,
                  name: item.formattedAddress || keyword,
                  address: item.formattedAddress || "",
                  location: item.location,
                }))
              : []
          );
        });
      });
    });
    if (!pois.length) {
      throw new Error("未搜索到相关位置");
    }
    mapSearchResults.value = pois;
  } catch (error) {
    mapSearchResults.value = [];
    ElMessage.warning(error?.message || "位置搜索失败");
  } finally {
    mapSearchLoading.value = false;
  }
};

const normalizeSearchTip = (tip, index) => ({
  id: tip.id || `tip-${index}`,
  name: tip.name || tip.district || mapSearchKeyword.value,
  address: tip.address || tip.district || "",
  district: tip.district || "",
  location: tip.location || null,
});

const ensureMapSearchServices = () => {
  if (!amapInstance) return;
  if (!autoCompleteInstance) {
    autoCompleteInstance = new amapInstance.AutoComplete({
      city: "郑州",
      citylimit: false,
    });
  }
  if (!geocoderInstance) {
    geocoderInstance = new amapInstance.Geocoder({
      city: "郑州",
    });
  }
};

const handleMapSearchInput = async () => {
  const keyword = mapSearchKeyword.value.trim();
  window.clearTimeout(mapSearchTimer);
  if (!keyword) {
    mapSearchResults.value = [];
    return;
  }

  if (!amapInstance || !mapInstance) {
    await initAttendanceMap();
  }
  if (!amapInstance) return;

  ensureMapSearchServices();
  mapSearchTimer = window.setTimeout(() => {
    autoCompleteInstance.search(keyword, (status, result) => {
      const tips = Array.isArray(result?.tips) ? result.tips : [];
      mapSearchResults.value =
        status === "complete"
          ? tips
              .filter((tip) => tip && tip.name)
              .slice(0, 8)
              .map(normalizeSearchTip)
          : [];
    });
  }, 180);
};

const initAttendanceMap = async () => {
  await nextTick();

  if (attendanceConfig.value.signMode !== "LOCATION") {
    mapInitError.value = "";
    return;
  }

  const container = document.getElementById("attendance-amap");
  if (!container) return;

  if (mapInstance) {
    mapInitError.value = "";
    syncMapOverlay();
    window.setTimeout(focusMapToConfig, 80);
    return;
  }

  try {
    amapInstance = await loadAmap();
    mapInstance = new amapInstance.Map(container, {
      zoom: 15,
      center: getConfiguredMapCenter(),
      resizeEnable: true,
      viewMode: "2D",
      features: ["bg", "road", "building", "point"],
    });

    mapInstance.on("click", async (event) => {
      mapSearchResults.value = [];
      await fillLocationByLngLat(event.lnglat);
    });

    mapInitError.value = "";
    syncMapOverlay();
    window.setTimeout(focusMapToConfig, 80);
    window.setTimeout(() => {
      const runtimeErrorMessage = getAmapRuntimeErrorMessage();
      if (runtimeErrorMessage && !mapInitError.value) {
        mapInitError.value = runtimeErrorMessage;
      }
    }, 1200);
  } catch (error) {
    console.error("高德地图初始化失败", error);
    mapInitError.value =
      error?.message || getAmapMissingConfigMessage() || "高德地图初始化失败";
  }
};

const destroyAttendanceMap = () => {
  if (mapInstance) {
    mapInstance.destroy();
  }
  mapInstance = null;
  markerInstance = null;
  circleInstance = null;
  placeSearchInstance = null;
  geocoderInstance = null;
  autoCompleteInstance = null;
  window.clearTimeout(mapSearchTimer);
};

const loadAttendanceConfig = async () => {
  try {
    const res = await request.get("/mobile/attendance/config");
    if (res?.code !== 1 || !res.data) {
      ElMessage.error(res?.msg || "加载考勤配置失败");
      return;
    }

    attendanceConfig.value = {
      workStartTime: res.data.workStartTime || "09:00",
      workEndTime: res.data.workEndTime || "18:00",
      signMode: res.data.signMode || "TIME",
      locationName: res.data.locationName || "",
      locationAddress: res.data.locationAddress || "",
      longitude: res.data.longitude ?? null,
      latitude: res.data.latitude ?? null,
      allowedRadius: Number(res.data.allowedRadius || 100),
      mapProvider: res.data.mapProvider || "AMAP",
    };
    if (activeTab.value === "config" && mapInstance) {
      await nextTick();
      syncMapOverlay();
      window.setTimeout(focusMapToConfig, 80);
    }
  } catch (error) {
    console.error("加载考勤配置失败", error);
    if (error?.response?.status === 401) {
      return;
    }
    ElMessage.error(error?.response?.data?.msg || "加载考勤配置失败");
  }
};

const saveAttendanceConfig = async () => {
  try {
    if (attendanceConfig.value.signMode === "LOCATION") {
      if (
        attendanceConfig.value.longitude == null ||
        attendanceConfig.value.latitude == null
      ) {
        ElMessage.warning("请先选择签到地点");
        return;
      }

      if (!attendanceConfig.value.locationName) {
        attendanceConfig.value.locationName = "考勤签到点";
      }
    }

    const payload = {
      ...attendanceConfig.value,
      allowedRadius: Number(attendanceConfig.value.allowedRadius) || 100,
    };

    const res = await request.post("/mobile/attendance/config", payload);
    if (res?.code === 1) {
      ElMessage.success("考勤规则已保存");
      await loadAttendanceConfig();
      await initAttendanceMap();
      return;
    }

    ElMessage.error(res?.msg || "保存失败");
  } catch (error) {
    console.error("保存考勤配置失败", error);
    if (error?.response?.status === 401) {
      return;
    }
    ElMessage.error(error?.response?.data?.msg || "保存考勤配置失败");
  }
};

const loadData = async () => {
  if (activeTab.value === "config") {
    await loadAttendanceConfig();
    await initAttendanceMap();
    return;
  }

  loading.value = true;
  try {
    let url = "";
    const params = {
      page: page.value,
      pageSize: pageSize.value,
      name: searchForm.value.name,
    };

    if (activeTab.value === "daily") {
      url = "/mobile/attendance/list";
      params.date = searchForm.value.date;
    } else if (activeTab.value === "stats") {
      url = "/mobile/attendance/monthly-stats";
      params.month = searchForm.value.month;
    } else {
      url = "/mobile/leave/list";
    }

    const res = await request.get(url, { params });
    if (res?.code === 1) {
      tableData.value = res.data?.rows || [];
      total.value = res.data?.total || 0;
    } else {
      ElMessage.error(res?.msg || "加载数据失败");
    }
  } catch (error) {
    console.error("加载数据失败", error);
    ElMessage.error("加载数据失败");
  } finally {
    loading.value = false;
  }
};

const handleExport = async () => {
  try {
    ElMessage.info("正在导出，请稍候");
    const res = await exportAttendanceApi({
      name: searchForm.value.name,
      date: searchForm.value.date,
    });

    const blob = new Blob([res]);
    const url = window.URL.createObjectURL(blob);
    const link = document.createElement("a");
    link.href = url;
    link.download = `考勤记录_${new Date().toLocaleDateString()}.xlsx`;
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);
    window.URL.revokeObjectURL(url);
    ElMessage.success("导出成功");
  } catch (error) {
    console.error("导出失败", error);
    ElMessage.error("导出失败");
  }
};

const handleAudit = async (id, status) => {
  try {
    const res = await request.put("/mobile/leave/audit", { id, status });
    if (res?.code === 1) {
      ElMessage.success("审批成功");
      tableData.value = tableData.value.map((item) =>
        item.id === id ? { ...item, status } : item
      );
    } else {
      ElMessage.error(res?.msg || "审批失败");
    }
  } catch (error) {
    console.error("审批失败", error);
    ElMessage.error("审批失败");
  }
};

const resetSearch = () => {
  searchForm.value = {
    name: "",
    date: new Date().toISOString().slice(0, 10),
    month: new Date().toISOString().slice(0, 7),
  };
  loadData();
};

const handleNewLeave = (data) => {
  ElNotification({
    title: "新的请假申请",
    message: `${data.studentName} 提交了请假申请，请及时处理`,
    type: "info",
    duration: 5000,
  });

  if (activeTab.value === "leave" && page.value === 1) {
    loadData();
  }
};

watch(activeTab, async (value) => {
  page.value = 1;
  if (value === "config") {
    await loadAttendanceConfig();
    await initAttendanceMap();
  } else {
    loadData();
  }
});

watch(
  () => attendanceConfig.value.signMode,
  async (value) => {
    if (activeTab.value !== "config") return;

    if (value === "LOCATION") {
      await initAttendanceMap();
    } else {
      mapInitError.value = "";
    }
  }
);

watch(
  () => attendanceConfig.value.allowedRadius,
  () => {
    syncMapOverlay();
    window.setTimeout(focusMapToConfig, 40);
  }
);

watch(
  () => [attendanceConfig.value.longitude, attendanceConfig.value.latitude],
  () => {
    syncMapOverlay();
    window.setTimeout(focusMapToConfig, 40);
  }
);

onMounted(() => {
  loadData();
  initLeaveWebSocket("teacher", null, handleNewLeave, null);
});

onBeforeUnmount(() => {
  closeLeaveWebSocket();
  destroyAttendanceMap();
});
</script>

<template>
  <div class="page-shell">
    <header class="page-header">
      <div class="page-header__text">
        <div class="page-header__eyebrow">Attendance · 考勤</div>
        <h1 class="page-header__title">考勤管理</h1>
        <p class="page-header__desc">
          查看考勤、审批请假，并配置普通签到或位置签到规则。
        </p>
      </div>
    </header>

    <div class="panel-card">
      <el-tabs v-model="activeTab">
        <el-tab-pane name="daily">
          <template #label
            ><el-icon><Calendar /></el-icon> 每日考勤明细</template
          >
        </el-tab-pane>
        <el-tab-pane name="stats">
          <template #label
            ><el-icon><Histogram /></el-icon> 月度考勤报表</template
          >
        </el-tab-pane>
        <el-tab-pane name="leave">
          <template #label
            ><el-icon><EditPen /></el-icon> 请假审批待办</template
          >
        </el-tab-pane>
        <el-tab-pane name="config">
          <template #label
            ><el-icon><Setting /></el-icon> 考勤规则设置</template
          >
          <div class="config-wrap">
            <div class="config-form">
              <el-form label-width="110px">
                <el-form-item label="签到时间">
                  <el-time-picker
                    v-model="attendanceConfig.workStartTime"
                    value-format="HH:mm"
                    format="HH:mm"
                  />
                </el-form-item>
                <el-form-item label="签退时间">
                  <el-time-picker
                    v-model="attendanceConfig.workEndTime"
                    value-format="HH:mm"
                    format="HH:mm"
                  />
                </el-form-item>
                <el-form-item label="打卡模式">
                  <el-radio-group v-model="attendanceConfig.signMode">
                    <el-radio label="TIME">普通签到</el-radio>
                    <el-radio label="LOCATION">位置签到</el-radio>
                  </el-radio-group>
                </el-form-item>

                <template v-if="attendanceConfig.signMode === 'LOCATION'">
                  <el-form-item label="签到点名称">
                    <el-input
                      v-model="attendanceConfig.locationName"
                      placeholder="例如：教学楼一层前台"
                    />
                  </el-form-item>
                  <el-form-item label="签到点地址">
                    <el-input
                      v-model="attendanceConfig.locationAddress"
                      type="textarea"
                      :rows="2"
                      placeholder="点击地图后自动回填，也可手动调整"
                    />
                  </el-form-item>
                  <el-form-item label="经度">
                    <el-input v-model="attendanceConfig.longitude" />
                  </el-form-item>
                  <el-form-item label="纬度">
                    <el-input v-model="attendanceConfig.latitude" />
                  </el-form-item>
                  <el-form-item label="允许范围">
                    <el-input-number
                      v-model="attendanceConfig.allowedRadius"
                      :min="20"
                      :step="10"
                    />
                    <span class="config-unit">米</span>
                  </el-form-item>
                </template>

                <el-form-item>
                  <el-button type="primary" @click="saveAttendanceConfig">
                    保存规则
                  </el-button>
                </el-form-item>
              </el-form>
            </div>

            <div
              v-if="attendanceConfig.signMode === 'LOCATION'"
              class="config-map"
            >
              <div class="config-map__header">
                <div>
                  <div class="config-map__title">高德地图选点</div>
                  <div class="config-map__subtitle">
                    搜索或点击地图设置签到中心点，橙色圆圈表示允许打卡范围。
                  </div>
                </div>
                <div class="config-map__badge">
                  {{ attendanceConfig.allowedRadius || 100 }} 米
                </div>
              </div>
              <div class="config-map__body">
                <div class="map-search">
                  <el-input
                    v-model="mapSearchKeyword"
                    placeholder="搜索位置，如：河南工程学院综合楼"
                    clearable
                    @input="handleMapSearchInput"
                    @keyup.enter="searchMapLocation"
                  >
                    <template #append>
                      <el-button
                        :icon="Search"
                        :loading="mapSearchLoading"
                        @click="searchMapLocation"
                      />
                    </template>
                  </el-input>
                  <el-button
                    class="map-search__current"
                    type="primary"
                    :icon="Aim"
                    :loading="currentLocationLoading"
                    @click="useCurrentAmapLocation"
                  >
                    使用当前位置
                  </el-button>
                  <div
                    v-if="mapSearchResults.length"
                    class="map-search__results"
                  >
                    <button
                      v-for="poi in mapSearchResults"
                      :key="poi.id || `${poi.name}-${poi.address}`"
                      type="button"
                      class="map-search__result"
                      @click="selectMapSearchResult(poi)"
                    >
                      <span class="map-search__name">{{ poi.name }}</span>
                      <span class="map-search__address">{{
                        formatPoiAddress(poi)
                      }}</span>
                    </button>
                  </div>
                </div>
                <div id="attendance-amap" class="amap-container"></div>
              </div>
              <div class="config-map__summary">
                <div class="config-map__summary-item">
                  <span>签到点</span>
                  <strong>{{
                    attendanceConfig.locationName || "未选择"
                  }}</strong>
                </div>
                <div class="config-map__summary-item">
                  <span>坐标</span>
                  <strong>
                    {{
                      attendanceConfig.longitude && attendanceConfig.latitude
                        ? `${attendanceConfig.longitude}, ${attendanceConfig.latitude}`
                        : "点击地图后生成"
                    }}
                  </strong>
                </div>
              </div>
              <div v-if="mapInitError" class="config-map__error">
                {{ mapInitError }}
              </div>
              <div class="config-hint">
                点击地图选择签到点，系统会自动回填经纬度和地址。
              </div>
            </div>
          </div>
        </el-tab-pane>
      </el-tabs>

      <el-form
        v-if="activeTab !== 'config'"
        :inline="true"
        :model="searchForm"
        class="search-bar"
      >
        <el-form-item label="姓名">
          <el-input
            v-model="searchForm.name"
            placeholder="搜索姓名"
            clearable
          />
        </el-form-item>
        <el-form-item v-if="activeTab === 'daily'" label="日期">
          <el-date-picker
            v-model="searchForm.date"
            type="date"
            value-format="YYYY-MM-DD"
          />
        </el-form-item>
        <el-form-item v-if="activeTab === 'stats'" label="月份">
          <el-date-picker
            v-model="searchForm.month"
            type="month"
            value-format="YYYY-MM"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="loadData">
            查询
          </el-button>
          <el-button :icon="Refresh" @click="resetSearch">重置</el-button>
          <el-button type="warning" :icon="Download" @click="handleExport">
            导出 Excel
          </el-button>
        </el-form-item>
      </el-form>

      <el-table
        v-if="activeTab !== 'config'"
        :data="tableData"
        v-loading="loading"
        border
        stripe
      >
        <template v-if="activeTab === 'daily'">
          <el-table-column prop="attendanceDate" label="日期" align="center" />
          <el-table-column
            prop="studentId"
            label="学号"
            width="90"
            align="center"
          />
          <el-table-column prop="studentName" label="姓名" align="center" />
          <el-table-column prop="clazzName" label="班级" align="center" />
          <el-table-column label="签到时间" align="center">
            <template #default="{ row }">
              <el-tag :type="row.checkInTime ? 'success' : 'info'">
                {{ row.checkInTime || "未签到" }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="签退时间" align="center">
            <template #default="{ row }">
              <el-tag :type="row.checkOutTime ? 'warning' : 'info'">
                {{ row.checkOutTime || "未签退" }}
              </el-tag>
            </template>
          </el-table-column>
        </template>

        <template v-if="activeTab === 'stats'">
          <el-table-column
            prop="studentId"
            label="学号"
            width="90"
            align="center"
          />
          <el-table-column prop="studentName" label="姓名" align="center" />
          <el-table-column prop="clazzName" label="班级" align="center" />
          <el-table-column prop="checkCount" label="打卡天数" align="center" />
          <el-table-column prop="absentCount" label="缺勤天数" align="center" />
          <el-table-column label="出勤率" align="center">
            <template #default="{ row }">
              <el-progress :percentage="row.attendanceRate" />
            </template>
          </el-table-column>
        </template>

        <template v-if="activeTab === 'leave'">
          <el-table-column
            prop="studentId"
            label="学号"
            width="90"
            align="center"
          />
          <el-table-column prop="studentName" label="姓名" align="center" />
          <el-table-column
            prop="startTime"
            label="开始时间"
            width="170"
            align="center"
          />
          <el-table-column
            prop="endTime"
            label="结束时间"
            width="170"
            align="center"
          />
          <el-table-column
            prop="reason"
            label="请假原因"
            show-overflow-tooltip
          />
          <el-table-column label="状态" width="100" align="center">
            <template #default="{ row }">
              <el-tag v-if="row.status === 0" type="warning">待审批</el-tag>
              <el-tag v-else-if="row.status === 1" type="success"
                >已批准</el-tag
              >
              <el-tag v-else type="danger">已驳回</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="150" align="center">
            <template #default="{ row }">
              <div v-if="row.status === 0">
                <el-button link type="primary" @click="handleAudit(row.id, 1)">
                  批准
                </el-button>
                <el-button link type="danger" @click="handleAudit(row.id, 2)">
                  驳回
                </el-button>
              </div>
              <span v-else>-</span>
            </template>
          </el-table-column>
        </template>
      </el-table>

      <el-pagination
        v-if="activeTab !== 'config'"
        v-model:current-page="page"
        v-model:page-size="pageSize"
        class="pagination"
        layout="total, prev, pager, next"
        :total="total"
        @current-change="loadData"
      />
    </div>
  </div>
</template>

<style scoped>
.config-wrap {
  display: grid;
  grid-template-columns: minmax(340px, 420px) minmax(0, 1fr);
  align-items: start;
  gap: 28px;
  padding: 22px 0 8px;
}

.config-form {
  min-width: 0;
  padding: 18px 18px 6px;
  border: 1px solid var(--color-border);
  border-radius: 8px;
  background: color-mix(in srgb, var(--color-card) 88%, #f8fafc);
}

.config-map {
  min-width: 0;
  padding: 16px;
  border: 1px solid var(--color-border);
  border-radius: 8px;
  background: var(--color-card);
  box-shadow: 0 14px 34px rgba(15, 23, 42, 0.08);
}

.config-map__header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 14px;
}

.config-map__title {
  font-size: 16px;
  font-weight: 650;
  color: var(--color-foreground);
}

.config-map__subtitle {
  margin-top: 4px;
  font-size: 13px;
  line-height: 1.5;
  color: var(--color-muted-foreground);
}

.config-map__badge {
  flex: 0 0 auto;
  min-width: 70px;
  padding: 7px 12px;
  border-radius: 999px;
  background: rgba(255, 107, 0, 0.1);
  color: #c2410c;
  font-size: 13px;
  font-weight: 650;
  text-align: center;
}

.config-map__body {
  position: relative;
  overflow: hidden;
  border: 1px solid rgba(148, 163, 184, 0.42);
  border-radius: 8px;
  background: #eef2f7;
}

.map-search {
  position: absolute;
  top: 14px;
  left: 14px;
  z-index: 5;
  display: grid;
  grid-template-columns: minmax(0, 1fr) auto;
  gap: 8px;
  width: min(430px, calc(100% - 28px));
  filter: drop-shadow(0 12px 22px rgba(15, 23, 42, 0.16));
}

.map-search__results {
  grid-column: 1 / -1;
  margin-top: 8px;
  max-height: 220px;
  overflow: auto;
  border: 1px solid var(--color-border);
  border-radius: 8px;
  background: var(--color-card);
  box-shadow: 0 16px 34px rgba(15, 23, 42, 0.18);
}

.map-search__current {
  min-width: 124px;
}

.map-search__result {
  width: 100%;
  display: flex;
  flex-direction: column;
  gap: 3px;
  padding: 10px 12px;
  border: 0;
  border-bottom: 1px solid var(--color-border);
  background: transparent;
  text-align: left;
  cursor: pointer;
}

.map-search__result:last-child {
  border-bottom: 0;
}

.map-search__result:hover {
  background: #f5f7fb;
}

.map-search__name {
  color: var(--color-foreground);
  font-size: 14px;
}

.map-search__address {
  color: var(--color-muted-foreground);
  font-size: 12px;
  line-height: 1.4;
}

.amap-container {
  width: 100%;
  min-height: 430px;
  overflow: hidden;
  background: #f8fafc;
}

.config-map__summary {
  display: grid;
  grid-template-columns: minmax(0, 1fr) minmax(0, 1.25fr);
  gap: 10px;
  margin-top: 12px;
}

.config-map__summary-item {
  min-width: 0;
  padding: 10px 12px;
  border: 1px solid var(--color-border);
  border-radius: 8px;
  background: #f8fafc;
}

.config-map__summary-item span {
  display: block;
  margin-bottom: 4px;
  color: var(--color-muted-foreground);
  font-size: 12px;
}

.config-map__summary-item strong {
  display: block;
  overflow: hidden;
  color: var(--color-foreground);
  font-size: 13px;
  font-weight: 650;
  line-height: 1.4;
  text-overflow: ellipsis;
  white-space: nowrap;
}

:deep(.amap-check-marker) {
  position: relative;
  width: 42px;
  height: 50px;
  pointer-events: none;
}

:deep(.amap-check-marker__halo) {
  position: absolute;
  left: 50%;
  bottom: 0;
  width: 28px;
  height: 9px;
  border-radius: 999px;
  background: rgba(194, 65, 12, 0.24);
  filter: blur(1px);
  transform: translateX(-50%);
}

:deep(.amap-check-pin) {
  position: absolute;
  left: 50%;
  bottom: 9px;
  width: 30px;
  height: 30px;
  border-radius: 50% 50% 50% 0;
  background: linear-gradient(135deg, #ef4444 0%, #f97316 100%);
  border: 3px solid #ffffff;
  box-shadow: 0 10px 20px rgba(239, 68, 68, 0.34);
  transform: translateX(-50%) rotate(-45deg);
  transform-origin: center;
}

:deep(.amap-check-pin__dot) {
  position: absolute;
  top: 6px;
  left: 6px;
  width: 12px;
  height: 12px;
  border-radius: 50%;
  background: #ffffff;
  box-shadow: inset 0 0 0 3px rgba(249, 115, 22, 0.16);
}

.config-map__error {
  margin-top: 10px;
  color: #c45656;
  font-size: 13px;
  line-height: 1.6;
}

.config-hint {
  margin-top: 10px;
  color: var(--color-muted-foreground);
  font-size: 13px;
}

.config-unit {
  margin-left: 8px;
  color: var(--color-muted-foreground);
}

.search-bar {
  margin-top: 20px;
}

.pagination {
  margin-top: 20px;
  justify-content: flex-end;
}

@media (max-width: 1100px) {
  .config-wrap {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 640px) {
  .config-map__header,
  .config-map__summary {
    grid-template-columns: 1fr;
  }

  .config-map__header {
    display: grid;
  }

  .config-map__badge {
    justify-self: start;
  }

  .amap-container {
    min-height: 360px;
  }
}
</style>
