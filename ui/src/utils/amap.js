const AMAP_KEY = (import.meta.env.VITE_AMAP_KEY || "").trim();
const AMAP_SECURITY_CODE = (
  import.meta.env.VITE_AMAP_SECURITY_CODE || ""
).trim();
const AMAP_SCRIPT_ID = "tails-amap-script";

let amapPromise = null;
const AMAP_RUNTIME_ERROR_KEY = "__tailsAmapRuntimeErrorMessage";

const setAmapRuntimeErrorMessage = (message = "") => {
  window[AMAP_RUNTIME_ERROR_KEY] = message;
};

export const getAmapRuntimeErrorMessage = () =>
  window[AMAP_RUNTIME_ERROR_KEY] || "";

export const getAmapConfigStatus = () => ({
  hasKey: !!AMAP_KEY,
  hasSecurityCode: !!AMAP_SECURITY_CODE,
});

export const getAmapMissingConfigMessage = () => {
  if (AMAP_KEY) {
    return "";
  }
  return "未配置高德地图 Key，请先补全 ui/.env 中的 VITE_AMAP_KEY。";
};

export const loadAmap = () => {
  if (window.AMap) {
    return Promise.resolve(window.AMap);
  }

  if (amapPromise) {
    return amapPromise;
  }

  amapPromise = new Promise((resolve, reject) => {
    if (!AMAP_KEY) {
      const message = getAmapMissingConfigMessage();
      reject(new Error(message));
      amapPromise = null;
      return;
    }

    if (AMAP_SECURITY_CODE) {
      window._AMapSecurityConfig = {
        securityJsCode: AMAP_SECURITY_CODE,
      };
    }

    if (!window._tailsAmapErrorListenerInstalled) {
      window._tailsAmapErrorListenerInstalled = true;
      window.addEventListener("error", (event) => {
        const message = event?.message || "";
        if (
          message.includes("USERKEY_PLAT_NOMATCH") ||
          message.includes("Unimplemented type: 3")
        ) {
          setAmapRuntimeErrorMessage(
            "高德地图底图加载异常，请检查 Key 白名单是否包含当前访问域名（如 localhost 或 127.0.0.1）。"
          );
          console.error(
            "高德地图授权或平台配置不匹配，请检查 Key 白名单是否包含当前访问域名"
          );
        }
      });
    }

    setAmapRuntimeErrorMessage("");

    const existed = document.getElementById(AMAP_SCRIPT_ID);
    if (existed) {
      existed.addEventListener("load", () => resolve(window.AMap), {
        once: true,
      });
      existed.addEventListener(
        "error",
        () => {
          amapPromise = null;
          reject(
            new Error("高德地图脚本加载失败，请检查网络或 Key 白名单配置。")
          );
        },
        { once: true }
      );
      return;
    }

    const script = document.createElement("script");
    script.id = AMAP_SCRIPT_ID;
    script.src = `https://webapi.amap.com/maps?v=2.0&key=${AMAP_KEY}&plugin=AMap.Geocoder,AMap.AutoComplete,AMap.PlaceSearch,AMap.Geolocation`;
    script.async = true;
    script.onload = () => resolve(window.AMap);
    script.onerror = () => {
      amapPromise = null;
      reject(new Error("高德地图脚本加载失败，请检查网络或 Key 白名单配置。"));
    };
    document.head.appendChild(script);
  });

  return amapPromise;
};

export const reverseGeocodeByAmap = async (longitude, latitude) => {
  const key = AMAP_KEY;
  if (!key || longitude == null || latitude == null) {
    return "";
  }

  const url =
    `https://restapi.amap.com/v3/geocode/regeo?output=json&location=${longitude},${latitude}` +
    `&key=${key}&radius=1000&extensions=base`;

  const response = await fetch(url);
  if (!response.ok) {
    throw new Error("逆地理编码请求失败");
  }

  const data = await response.json();
  if (data.status !== "1") {
    throw new Error(data.info || "逆地理编码失败");
  }

  return data.regeocode?.formatted_address || "";
};

export const getAmapCurrentLocation = async () => {
  const AMap = await loadAmap();

  return new Promise((resolve, reject) => {
    AMap.plugin("AMap.Geolocation", () => {
      const geolocation = new AMap.Geolocation({
        enableHighAccuracy: true,
        timeout: 12000,
        needAddress: true,
        extensions: "base",
        GeoLocationFirst: true,
      });

      geolocation.getCurrentPosition((status, result) => {
        if (status === "complete" && result?.position) {
          resolve({
            longitude: Number(result.position.lng),
            latitude: Number(result.position.lat),
            accuracy: result.accuracy == null ? null : Number(result.accuracy),
            address: result.formattedAddress || "",
          });
          return;
        }

        reject(new Error(result?.message || result?.info || "高德定位失败"));
      });
    });
  });
};

export const calculateDistanceMeters = (lat1, lng1, lat2, lng2) => {
  if (
    [lat1, lng1, lat2, lng2].some(
      (item) => item == null || Number.isNaN(Number(item))
    )
  ) {
    return null;
  }

  const toRadians = (value) => (Number(value) * Math.PI) / 180;
  const earthRadius = 6371000;
  const latRad1 = toRadians(lat1);
  const latRad2 = toRadians(lat2);
  const deltaLat = latRad2 - latRad1;
  const deltaLng = toRadians(Number(lng2) - Number(lng1));

  const a =
    Math.sin(deltaLat / 2) * Math.sin(deltaLat / 2) +
    Math.cos(latRad1) *
      Math.cos(latRad2) *
      Math.sin(deltaLng / 2) *
      Math.sin(deltaLng / 2);
  const c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

  return Math.round(earthRadius * c);
};
