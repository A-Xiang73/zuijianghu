using UnityEditor;
using UnityEditor.Build.Reporting;
using UnityEditor.SceneManagement;
using UnityEngine;
using System.IO;
using System;
using Jianghu.UnityView;

namespace Jianghu.EditorTools {
    public static class BitaoTools {
        const string Scene="Assets/Scenes/Bitao.unity";
        [MenuItem("Jianghu/Open Bitao")]
        public static void Open(){
            if(EditorSceneManager.SaveCurrentModifiedScenesIfUserWantsTo())EditorSceneManager.OpenScene(Scene);
        }
        [MenuItem("Jianghu/Verify Bitao")]
        public static void Verify(){
            var level=new Level(Resources.Load<TextAsset>("Bitao").text);
            if(!AssetDatabase.LoadAssetAtPath<SceneAsset>(Scene) ||
                !Resources.Load<Texture2D>("Hud") || !Resources.Load<Texture2D>("Mountain") ||
                !Resources.Load<Shader>("TerrainDetail") || !Resources.Load<Shader>("PeachToon") || !Resources.Load<Font>("JianghuUI") ||
                !HasComponent() ||
                level.Route(level.Spawn,level.Door)==null)
                throw new InvalidDataException("Check Bitao assets and routing");
            Debug.Log("Bitao resource and scene inspection passed.");
        }
        static bool HasComponent(){
            var scene=UnityEngine.SceneManagement.SceneManager.GetSceneByPath(Scene);
            bool temporary=!scene.isLoaded;
            if(temporary)scene=EditorSceneManager.OpenScene(Scene,OpenSceneMode.Additive);
            try{
                foreach(var root in scene.GetRootGameObjects()){
                    var component=root.GetComponent<BitaoClient>();
                    if(component)return true;
                }
                throw new InvalidDataException("Missing BitaoClient in "+Scene);
            } finally { if(temporary)EditorSceneManager.CloseScene(scene,true); }
        }
        [MenuItem("Jianghu/Build Android APK")]
        public static void BuildAndroid(){
            Verify();
            if(EditorUserBuildSettings.activeBuildTarget!=BuildTarget.Android)
                throw new InvalidOperationException("Switch to Android or use -buildTarget Android.");
            Directory.CreateDirectory("Build");
            EditorUserBuildSettings.buildAppBundle=false;
            var report=BuildPipeline.BuildPlayer(new BuildPlayerOptions{
                scenes=new[]{Scene},locationPathName="Build/Bitao.apk",
                target=BuildTarget.Android,options=BuildOptions.Development});
            if(report.summary.result!=BuildResult.Succeeded)throw new Exception("Android build failed");
        }
    }
}
