"""The shared pin owns release faults; this project owns its selected source contracts."""
import subprocess
import sys
import unittest
from tools.workflows import ROOT, tooling_root, shared_module


class SharedWorkflows(unittest.TestCase):
    def test_inspected_shared_contract_and_fault_suite(self):
        root=tooling_root()
        subprocess.run([sys.executable,'-m','unittest','discover','-s','tools/tests','-v'],cwd=root,check=True)

    def test_project_targets_and_roles_derive_from_original_owners(self):
        project=shared_module('project')
        config=project.load(ROOT)
        self.assertEqual(config['project'], {
            'repository': 'inherent-design/re-form', 'displayName': 're:form',
            'modId': 're_form', 'artifactPrefix': 're-form'})
        selected=project.targets(ROOT,config)
        self.assertEqual({t['key'] for t in selected},{'fabric-1_21_1','neoforge-1_21_1','fabric-26_3','neoforge-26_3'})
        artifacts=project.artifact_selection(config,selected,project.version(ROOT,config))
        self.assertEqual(len(artifacts),12)
        from tools.targets import release_assets
        self.assertEqual({a['filename'] for a in artifacts}, release_assets(ROOT, project.version(ROOT,config)))
        self.assertEqual({a['role'] for a in artifacts},{'binary','sources','pom'})
        self.assertTrue(all(a['input']=='build/distributions/'+a['filename'] for a in artifacts))

    def test_wrappers_match_exact_pin_and_draft_authority(self):
        project=shared_module('project');config=project.load(ROOT)
        shared_module('wrappers').apply(ROOT,config,'mod-workflows.json',True)
        self.assertEqual(config['release']['mode'],'draft')
        self.assertEqual(config['release']['branch'],'main')
        self.assertEqual(config['providers']['config'],'release-providers.json')
        self.assertTrue(config['security']['enabled'])
