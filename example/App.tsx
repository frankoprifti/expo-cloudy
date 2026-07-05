import { CloudyView, CloudyProgressive } from 'expo-cloudy';
import { StatusBar } from 'expo-status-bar';
import { useState } from 'react';
import {
  ScrollView,
  StyleSheet,
  Switch,
  Text,
  View,
} from 'react-native';

// A colourful grid used as the content we blur, so the effect is easy to see.
function Content() {
  const colors = [
    '#F94144', '#F3722C', '#F8961E', '#F9C74F',
    '#90BE6D', '#43AA8B', '#577590', '#277DA1',
    '#9D4EDD', '#3A86FF', '#FB5607', '#FFBE0B',
  ];
  return (
    <View style={styles.grid}>
      {colors.map((c, i) => (
        <View key={i} style={[styles.cell, { backgroundColor: c }]}>
          <Text style={styles.cellText}>{i + 1}</Text>
        </View>
      ))}
    </View>
  );
}

function Demo({
  title,
  progressive,
  radius = 25,
}: {
  title: string;
  progressive?: any;
  radius?: number;
}) {
  return (
    <View style={styles.demo}>
      <Text style={styles.demoTitle}>{title}</Text>
      <CloudyView
        radius={radius}
        progressive={progressive}
        style={styles.card}
      >
        <Content />
      </CloudyView>
    </View>
  );
}

export default function App() {
  const [enabled, setEnabled] = useState(true);
  const [radius, setRadius] = useState(25);

  return (
    <View style={styles.root}>
      <StatusBar style="light" />
      <ScrollView contentContainerStyle={styles.scroll}>
        <Text style={styles.h1}>expo-cloudy</Text>
        <Text style={styles.subtitle}>Progressive (gradient) blur</Text>

        <View style={styles.controlRow}>
          <Text style={styles.controlLabel}>Enabled</Text>
          <Switch value={enabled} onValueChange={setEnabled} />
        </View>
        <View style={styles.controlRow}>
          <Text style={styles.controlLabel}>Radius: {radius}px</Text>
          <View style={styles.radiusButtons}>
            {[0, 15, 25, 40].map((r) => (
              <Text
                key={r}
                onPress={() => setRadius(r)}
                style={[
                  styles.radiusButton,
                  radius === r && styles.radiusButtonActive,
                ]}
              >
                {r}
              </Text>
            ))}
          </View>
        </View>

        <View style={styles.demo}>
          <Text style={styles.demoTitle}>Live (controls above)</Text>
          <CloudyView
            radius={radius}
            enabled={enabled}
            progressive={CloudyProgressive.TopToBottom()}
            style={styles.card}
          >
            <Content />
          </CloudyView>
        </View>

        <Demo title="None (uniform)" progressive={CloudyProgressive.None()} />
        <Demo
          title="Top → Bottom"
          progressive={CloudyProgressive.TopToBottom()}
        />
        <Demo
          title="Bottom → Top"
          progressive={CloudyProgressive.BottomToTop()}
        />
        <Demo
          title="Left → Right"
          progressive={CloudyProgressive.LeftToRight()}
        />
        <Demo
          title="Right → Left"
          progressive={CloudyProgressive.RightToLeft()}
        />
        <Demo title="Edges (vignette)" progressive={CloudyProgressive.Edges(0.4)} radius={30} />

        <View style={{ height: 48 }} />
      </ScrollView>
    </View>
  );
}

const styles = StyleSheet.create({
  root: {
    flex: 1,
    backgroundColor: '#0d0d10',
  },
  scroll: {
    padding: 20,
    paddingTop: 72,
  },
  h1: {
    color: '#fff',
    fontSize: 32,
    fontWeight: '800',
  },
  subtitle: {
    color: '#9aa0a6',
    fontSize: 16,
    marginBottom: 20,
  },
  controlRow: {
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'space-between',
    paddingVertical: 8,
  },
  controlLabel: {
    color: '#e8eaed',
    fontSize: 15,
  },
  radiusButtons: {
    flexDirection: 'row',
    gap: 8,
  },
  radiusButton: {
    color: '#9aa0a6',
    fontSize: 15,
    paddingHorizontal: 12,
    paddingVertical: 4,
    borderRadius: 8,
    overflow: 'hidden',
    backgroundColor: '#1c1c22',
  },
  radiusButtonActive: {
    color: '#fff',
    backgroundColor: '#3a86ff',
  },
  demo: {
    marginTop: 24,
  },
  demoTitle: {
    color: '#e8eaed',
    fontSize: 15,
    fontWeight: '600',
    marginBottom: 8,
  },
  card: {
    height: 200,
    borderRadius: 16,
    overflow: 'hidden',
  },
  grid: {
    flex: 1,
    flexDirection: 'row',
    flexWrap: 'wrap',
  },
  cell: {
    width: '25%',
    height: '33.333%',
    alignItems: 'center',
    justifyContent: 'center',
  },
  cellText: {
    color: 'rgba(255,255,255,0.9)',
    fontSize: 22,
    fontWeight: '700',
  },
});
